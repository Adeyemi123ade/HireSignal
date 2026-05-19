-- 1. Job Postings RLS
-- Recruiters can manage (Insert, Update, Delete) their own job postings
CREATE POLICY "Recruiters manage own jobs" ON job_postings
    FOR ALL USING (auth.uid() = recruiter_id);

-- 2. Job Applications RLS
-- Recruiters can view applications for THEIR job postings
CREATE POLICY "Recruiters view applications for own jobs" ON job_applications
    FOR SELECT USING (
        EXISTS (
            SELECT 1 FROM job_postings
            WHERE job_postings.id = job_applications.job_id
            AND job_postings.recruiter_id = auth.uid()
        )
    );

-- Candidates can view their own applications
CREATE POLICY "Candidates view own applications" ON job_applications
    FOR SELECT USING (auth.uid() = candidate_id);

-- Candidates can apply to jobs
CREATE POLICY "Candidates can apply" ON job_applications
    FOR INSERT WITH CHECK (
        EXISTS (
            SELECT 1 FROM profiles
            WHERE id = auth.uid() AND role = 'CANDIDATE'
        )
    );

-- 3. Profiles RLS update
-- Recruiters should be able to view profiles of candidates who applied to their jobs
CREATE POLICY "Recruiters view applicant profiles" ON profiles
    FOR SELECT USING (
        EXISTS (
            SELECT 1 FROM job_applications ja
            JOIN job_postings jp ON ja.job_id = jp.id
            WHERE ja.candidate_id = profiles.id
            AND jp.recruiter_id = auth.uid()
        )
    );
