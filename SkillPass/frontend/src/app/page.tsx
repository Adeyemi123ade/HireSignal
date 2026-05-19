LANDING PAGE PATCHES — src/app/page.tsx
Apply each find → replace below. These are exact string matches.

──────────────────────────────────────────────────────────────
PATCH 1 — "Get Started Now" CTA button
──────────────────────────────────────────────────────────────
FIND:
              <Button size="lg" className="h-16 px-12 text-lg bg-white text-[#6366f1] hover:bg-white/90 rounded-full font-bold shadow-2xl">
                Get Started Now
              </Button>

REPLACE WITH:
              <Button size="lg" className="h-16 px-12 text-lg bg-white text-[#6366f1] hover:bg-white/90 rounded-full font-bold shadow-2xl" asChild>
                <Link href="/register">Get Started Now</Link>
              </Button>

──────────────────────────────────────────────────────────────
PATCH 2 — "Talk to Sales" CTA button
──────────────────────────────────────────────────────────────
FIND:
              <Button size="lg" variant="outline" className="h-16 px-12 text-lg border-white/20 text-white hover:bg-white/10 rounded-full font-bold">
                Talk to Sales
              </Button>

REPLACE WITH:
              <Button size="lg" variant="outline" className="h-16 px-12 text-lg border-white/20 text-white hover:bg-white/10 rounded-full font-bold" asChild>
                <Link href="mailto:sales@skillpass.io">Talk to Sales</Link>
              </Button>

──────────────────────────────────────────────────────────────
PATCH 3 — Footer candidate links
──────────────────────────────────────────────────────────────
FIND:
              <Link href="#" className="text-sm text-[#94A3B8] hover:text-[#6366f1] transition-colors">Free Assessments</Link>
              <Link href="#" className="text-sm text-[#94A3B8] hover:text-[#6366f1] transition-colors">Trust Level Guide</Link>
              <Link href="#" className="text-sm text-[#94A3B8] hover:text-[#6366f1] transition-colors">Success Stories</Link>

REPLACE WITH:
              <Link href="/assessments" className="text-sm text-[#94A3B8] hover:text-[#6366f1] transition-colors">Free Assessments</Link>
              <Link href="/talent" className="text-sm text-[#94A3B8] hover:text-[#6366f1] transition-colors">Trust Level Guide</Link>
              <Link href="/faq" className="text-sm text-[#94A3B8] hover:text-[#6366f1] transition-colors">FAQ</Link>

──────────────────────────────────────────────────────────────
PATCH 4 — Footer recruiter links
──────────────────────────────────────────────────────────────
FIND:
              <Link href="#" className="text-sm text-[#94A3B8] hover:text-[#6366f1] transition-colors">Pipeline Management</Link>
              <Link href="#" className="text-sm text-[#94A3B8] hover:text-[#6366f1] transition-colors">Intelligence Dash</Link>
              <Link href="#" className="text-sm text-[#94A3B8] hover:text-[#6366f1] transition-colors">Enterprise Pricing</Link>

REPLACE WITH:
              <Link href="/recruiter/pipelines" className="text-sm text-[#94A3B8] hover:text-[#6366f1] transition-colors">Pipeline Management</Link>
              <Link href="/recruiter/dashboard" className="text-sm text-[#94A3B8] hover:text-[#6366f1] transition-colors">Recruiter Dashboard</Link>
              <Link href="/pricing" className="text-sm text-[#94A3B8] hover:text-[#6366f1] transition-colors">Pricing</Link>

──────────────────────────────────────────────────────────────
PATCH 5 — Footer legal links
──────────────────────────────────────────────────────────────
FIND:
            <Link href="#" className="text-[11px] text-[#94A3B8] hover:text-[#6366f1] transition-colors font-medium">Privacy</Link>
            <Link href="#" className="text-[11px] text-[#94A3B8] hover:text-[#6366f1] transition-colors font-medium">Ethics</Link>
            <Link href="#" className="text-[11px] text-[#94A3B8] hover:text-[#6366f1] transition-colors font-medium">Terms</Link>

REPLACE WITH:
            <Link href="/faq" className="text-[11px] text-[#94A3B8] hover:text-[#6366f1] transition-colors font-medium">FAQ</Link>
            <Link href="/solutions" className="text-[11px] text-[#94A3B8] hover:text-[#6366f1] transition-colors font-medium">Solutions</Link>
            <Link href="/pricing" className="text-[11px] text-[#94A3B8] hover:text-[#6366f1] transition-colors font-medium">Pricing</Link>