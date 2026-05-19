-- 1. Expanded Enums
DO $$ BEGIN
    CREATE TYPE assessment_status AS ENUM ('DRAFT', 'PUBLISHED', 'ARCHIVED');
    CREATE TYPE question_type AS ENUM ('MULTIPLE_CHOICE', 'TECHNICAL_SCENARIO', 'VIDEO_RESPONSE', 'BEHAVIORAL');
    CREATE TYPE difficulty_level AS ENUM ('JUNIOR', 'INTERMEDIATE', 'SENIOR', 'EXPERT');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

-- 2. Skills Taxonomy Table
CREATE TABLE IF NOT EXISTS skills (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    name TEXT UNIQUE NOT NULL,
    category TEXT, -- e.g., 'Backend', 'Frontend', 'Soft Skills'
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 3. Assessments Table (Template for evaluations)
CREATE TABLE IF NOT EXISTS assessments (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    title TEXT NOT NULL,
    description TEXT,
    slug TEXT UNIQUE NOT NULL,
    status assessment_status DEFAULT 'DRAFT',
    duration_minutes INTEGER DEFAULT 30,
    passing_score INTEGER DEFAULT 70,
    skill_domain TEXT,
    target_level difficulty_level DEFAULT 'INTERMEDIATE',
    ai_generated BOOLEAN DEFAULT FALSE,
    webcam_required BOOLEAN DEFAULT FALSE,
    created_by UUID REFERENCES profiles(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- 4. Questions Table
CREATE TABLE IF NOT EXISTS questions (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    assessment_id UUID REFERENCES assessments(id) ON DELETE CASCADE,
    question_type question_type NOT NULL,
    question_text TEXT NOT NULL,
    explanation TEXT,
    points INTEGER DEFAULT 10,
    difficulty difficulty_level DEFAULT 'INTERMEDIATE',
    display_order INTEGER,
    options JSONB, -- For MCQs: [{"id": 1, "text": "...", "is_correct": true}, ...]
    requires_ai_evaluation BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 5. Enhanced Assessment Sessions (Linking back to Template)
-- We add the template link to the existing session table from migration 0
ALTER TABLE assessment_sessions 
ADD COLUMN IF NOT EXISTS assessment_id UUID REFERENCES assessments(id) ON DELETE SET NULL,
ADD COLUMN IF NOT EXISTS result_metadata JSONB;

-- 6. RLS Policies for Assessments
ALTER TABLE assessments ENABLE ROW LEVEL SECURITY;
ALTER TABLE questions ENABLE ROW LEVEL SECURITY;
ALTER TABLE skills ENABLE ROW LEVEL SECURITY;

-- Recruiters can manage their own assessments
CREATE POLICY "Recruiters manage own assessments" ON assessments
    FOR ALL USING (
        EXISTS (
            SELECT 1 FROM profiles 
            WHERE id = auth.uid() AND role = 'RECRUITER'
        ) AND created_by = auth.uid()
    );

-- Candidates can view PUBLISHED assessments
CREATE POLICY "Candidates view published assessments" ON assessments
    FOR SELECT USING (status = 'PUBLISHED');

-- Questions follow assessment visibility
CREATE POLICY "Viewable questions" ON questions
    FOR SELECT USING (
        EXISTS (
            SELECT 1 FROM assessments a 
            WHERE a.id = questions.assessment_id AND a.status = 'PUBLISHED'
        )
    );

-- Skills are public
CREATE POLICY "Public skills" ON skills FOR SELECT TO public USING (true);
