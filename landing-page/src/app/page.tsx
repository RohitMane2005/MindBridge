"use client";

import { useState } from "react";

/* ── Nav ── */
function Nav() {
  return (
    <nav className="nav">
      <div className="container nav-inner">
        <a href="#" className="nav-logo">
          <div className="nav-logo-icon">🧡</div>
          <span className="nav-logo-text">MindBridge</span>
        </a>
        <ul className="nav-links">
          <li><a href="#features">Features</a></li>
          <li><a href="#how-it-works">How It Works</a></li>
          <li><a href="#safety">Safety</a></li>
          <li><a href="#faq">FAQ</a></li>
          <li>
            <a
              href="https://wa.me/919999999999?text=Hi%20MindBridge!"
              className="btn btn-primary"
              style={{ padding: "0.6rem 1.5rem", fontSize: "0.85rem" }}
            >
              💬 Chat on WhatsApp
            </a>
          </li>
        </ul>
      </div>
    </nav>
  );
}

/* ── Hero ── */
function Hero() {
  return (
    <section className="hero section" id="hero">
      <div className="container hero-content">
        <div className="hero-badge">
          <span className="hero-badge-dot" />
          WhatsApp-native · No app install · 100% Private
        </div>

        <h1>
          Your{" "}
          <span className="gradient-text">Emotional Support</span>
          <br />
          Companion — In Marathi
        </h1>

        <p className="hero-subtitle">
          Exam pressure, job stress, loneliness, family expectations —
          <br />
          MindBridge listens, understands, and supports you.
          <br />
          On WhatsApp. In Marathi. Anytime.
        </p>

        <div className="hero-cta">
          <a
            href="https://wa.me/919999999999?text=Hi%20MindBridge!"
            className="btn btn-primary"
          >
            💬 Start on WhatsApp
          </a>
          <a href="#how-it-works" className="btn btn-secondary">
            How does it work? →
          </a>
        </div>

        <div className="hero-stats">
          <div className="hero-stat">
            <div className="hero-stat-value">100%</div>
            <div className="hero-stat-label">Private & Secure</div>
          </div>
          <div className="hero-stat">
            <div className="hero-stat-value">Free</div>
            <div className="hero-stat-label">MVP Access</div>
          </div>
          <div className="hero-stat">
            <div className="hero-stat-value">24/7</div>
            <div className="hero-stat-label">Always Available</div>
          </div>
        </div>
      </div>
    </section>
  );
}

/* ── Problem ── */
function Problem() {
  return (
    <section className="section" style={{ paddingTop: 0 }}>
      <div className="container">
        <div
          className="safety-banner"
          style={{
            background:
              "linear-gradient(135deg, rgba(255,107,53,0.06) 0%, rgba(255,159,28,0.06) 100%)",
          }}
        >
          <h3>😔 Does this sound like you?</h3>
          <p style={{ fontSize: "1.05rem" }}>
            &quot;Exam tension never ends, placement isn&apos;t happening,
            family asks every day, there&apos;s no one to talk to,
            English apps don&apos;t feel right,
            and therapy is too expensive...&quot;
          </p>
          <p
            style={{
              marginTop: "1.5rem",
              color: "var(--primary)",
              fontWeight: 600,
            }}
          >
            You&apos;re not alone. MindBridge was built for you. 🧡
          </p>
        </div>
      </div>
    </section>
  );
}

/* ── Features ── */
function Features() {
  const features = [
    {
      icon: "💬",
      title: "AI Emotional Chat",
      desc: "Talk freely in Marathi. MindBridge listens, validates your feelings, and encourages self-reflection. Zero judgment, zero clinical jargon.",
    },
    {
      icon: "🎤",
      title: "Voice Note Support",
      desc: "Don't feel like typing? Send a voice note in Marathi! Our AI listens to your voice and responds with care.",
    },
    {
      icon: "📊",
      title: "Daily Mood Check-in",
      desc: "A quick daily check — mood, stress, sleep, energy. Track your emotional health over time and spot patterns.",
    },
    {
      icon: "📝",
      title: "Emotional Journal",
      desc: "AI-guided journaling with Marathi prompts. Write out your feelings — self-awareness grows with every entry.",
    },
    {
      icon: "🛡️",
      title: "Crisis Support",
      desc: "In moments of crisis, trained helpline information is provided immediately. Your safety is our top priority.",
    },
    {
      icon: "🧠",
      title: "Emotional Memory",
      desc: "MindBridge remembers your emotional patterns. Every conversation becomes more personal and relevant over time.",
    },
  ];

  return (
    <section className="section" id="features">
      <div className="container">
        <div className="section-header">
          <div className="section-label">Features</div>
          <h2 className="section-title">
            Built for Your{" "}
            <span className="gradient-text">Emotional Wellness</span>
          </h2>
          <p className="section-desc">
            All on WhatsApp — no app download needed. Just send a message.
          </p>
        </div>

        <div className="features-grid">
          {features.map((f, i) => (
            <div key={i} className="glass-card feature-card">
              <div className="feature-icon">{f.icon}</div>
              <h3>{f.title}</h3>
              <p>{f.desc}</p>
            </div>
          ))}
        </div>
      </div>
    </section>
  );
}

/* ── Chat Demo ── */
function ChatDemo() {
  return (
    <section className="section" id="demo">
      <div className="container">
        <div className="section-header">
          <div className="section-label">Live Preview</div>
          <h2 className="section-title">
            See <span className="gradient-text">MindBridge</span> in Action
          </h2>
          <p className="section-desc">
            A real conversation — in Marathi, with emotional intelligence.
          </p>
        </div>

        <div className="chat-demo">
          <div className="chat-header">
            <div className="chat-avatar">🧡</div>
            <div>
              <div className="chat-name">MindBridge Marathi</div>
              <div className="chat-status">online</div>
            </div>
          </div>
          <div className="chat-body">
            <div className="chat-bubble user">
              सगळं हातातून निसटतंय असं वाटतंय. Exam चा pressure खूप आहे.
            </div>
            <div className="chat-bubble bot">
              असं वाटत असेल तर खूप exhausting वाटत असेल…
              तुला सर्वात जास्त कोणत्या गोष्टीचं ओझं वाटतंय?
            </div>
            <div className="chat-bubble user">
              सगळ्या subjects चा backlog आहे आणि घरचे रोज placement बद्दल
              विचारतात 😔
            </div>
          </div>
        </div>

        <p
          style={{
            textAlign: "center",
            color: "var(--text-muted)",
            marginTop: "1.5rem",
            fontSize: "0.85rem",
          }}
        >
          ↑ The chatbot speaks natural Marathi — not translated English.
        </p>
      </div>
    </section>
  );
}

/* ── How It Works ── */
function HowItWorks() {
  return (
    <section className="section" id="how-it-works">
      <div className="container">
        <div className="section-header">
          <div className="section-label">How It Works</div>
          <h2 className="section-title">
            Get Started in{" "}
            <span className="gradient-text">3 Simple Steps</span>
          </h2>
        </div>

        <div className="steps-grid">
          <div className="step-card">
            <div className="step-number">1</div>
            <h3>Send a WhatsApp Message</h3>
            <p>
              Click the button below or scan the QR code. Just send
              &quot;Hi&quot; — that&apos;s it!
            </p>
          </div>
          <div className="step-card">
            <div className="step-number">2</div>
            <h3>Talk About How You Feel</h3>
            <p>
              Share what&apos;s on your mind in Marathi, Hinglish, or English
              — via text or voice note.
            </p>
          </div>
          <div className="step-card">
            <div className="step-number">3</div>
            <h3>Get Emotional Support</h3>
            <p>
              The AI listens, validates your feelings, and responds with
              warmth. No judgment. No clinical jargon.
            </p>
          </div>
        </div>
      </div>
    </section>
  );
}

/* ── Why MindBridge ── */
function WhyMindBridge() {
  const comparisons = [
    { others: "English-first apps", us: "Marathi & Hinglish native" },
    { others: "Westernised responses", us: "Culturally aware (Indian family dynamics, social context)" },
    { others: "App install required", us: "WhatsApp-native, zero friction" },
    { others: "Clinical framing", us: "Companion framing, stigma-free" },
    { others: "Generic AI support", us: "Regional emotional intelligence" },
    { others: "₹1,000–3,000/session therapy", us: "Free during MVP" },
  ];

  return (
    <section className="section">
      <div className="container">
        <div className="section-header">
          <div className="section-label">Why MindBridge</div>
          <h2 className="section-title">
            Not Another{" "}
            <span className="gradient-text">English Therapy App</span>
          </h2>
          <p className="section-desc">
            Existing mental health apps fail Indian youth. MindBridge is
            different.
          </p>
        </div>

        <div
          style={{
            maxWidth: 700,
            margin: "3rem auto 0",
            display: "flex",
            flexDirection: "column",
            gap: "0.75rem",
          }}
        >
          {comparisons.map((c, i) => (
            <div
              key={i}
              className="glass-card"
              style={{
                display: "grid",
                gridTemplateColumns: "1fr auto 1fr",
                alignItems: "center",
                gap: "1rem",
                padding: "1rem 1.5rem",
              }}
            >
              <span
                style={{
                  color: "var(--text-muted)",
                  textDecoration: "line-through",
                  fontSize: "0.9rem",
                }}
              >
                {c.others}
              </span>
              <span style={{ color: "var(--primary)", fontWeight: 700 }}>→</span>
              <span style={{ color: "var(--text-primary)", fontWeight: 600, fontSize: "0.9rem" }}>
                {c.us}
              </span>
            </div>
          ))}
        </div>
      </div>
    </section>
  );
}

/* ── Testimonials ── */
function Testimonials() {
  const testimonials = [
    {
      quote:
        "At 2 AM, there was no one to talk to. MindBridge listened without judgment. Finally, something that speaks my language.",
      name: "Engineering Student",
      role: "Pune, 20",
      emoji: "👨‍🎓",
    },
    {
      quote:
        "Placement wasn't happening, and family kept asking every day. After talking to MindBridge, I felt a little lighter.",
      name: "Job Seeker",
      role: "Nashik, 23",
      emoji: "👩‍💻",
    },
    {
      quote:
        "Living alone in the city gets really lonely. The daily mood check-in helped me become more self-aware.",
      name: "Working Professional",
      role: "Mumbai, 26",
      emoji: "👨‍💼",
    },
  ];

  return (
    <section className="section" id="testimonials">
      <div className="container">
        <div className="section-header">
          <div className="section-label">User Stories</div>
          <h2 className="section-title">
            From People{" "}
            <span className="gradient-text">Just Like You</span>
          </h2>
        </div>

        <div className="testimonials-grid">
          {testimonials.map((t, i) => (
            <div key={i} className="glass-card testimonial-card">
              <p className="testimonial-quote">&ldquo;{t.quote}&rdquo;</p>
              <div className="testimonial-author">
                <div className="testimonial-avatar">{t.emoji}</div>
                <div>
                  <div className="testimonial-name">{t.name}</div>
                  <div className="testimonial-role">{t.role}</div>
                </div>
              </div>
            </div>
          ))}
        </div>
      </div>
    </section>
  );
}

/* ── Safety ── */
function Safety() {
  return (
    <section className="section" id="safety">
      <div className="container">
        <div className="section-header">
          <div className="section-label">🛡️ Safety First</div>
          <h2 className="section-title">
            Your <span className="gradient-text">Safety</span> Is Our Priority
          </h2>
          <p className="section-desc">
            MindBridge is not a therapist — but in moments of crisis, it
            immediately provides trained helpline information.
          </p>
        </div>

        <div className="safety-banner">
          <h3>🆘 Crisis Helplines</h3>
          <p>
            If you or someone you know needs help —
          </p>
          <div className="helpline-grid">
            <div className="helpline-item">
              <div className="helpline-name">iCall</div>
              <div className="helpline-number">9152987821</div>
            </div>
            <div className="helpline-item">
              <div className="helpline-name">Vandrevala Foundation</div>
              <div className="helpline-number">1860-2662-345</div>
            </div>
            <div className="helpline-item">
              <div className="helpline-name">AASRA</div>
              <div className="helpline-number">9820466726</div>
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}

/* ── FAQ ── */
function FAQ() {
  const [openIndex, setOpenIndex] = useState<number | null>(null);

  const faqs = [
    {
      q: "What is MindBridge?",
      a: "MindBridge is a Marathi-first AI emotional support companion. You can share your feelings on WhatsApp in Marathi, and MindBridge will listen, validate, and support you emotionally.",
    },
    {
      q: "Is this therapy?",
      a: "No. MindBridge is not a therapist, doctor, or counsellor. It is an emotional support companion — like a non-judgmental friend who listens. For serious mental health issues, please seek professional help.",
    },
    {
      q: "Is my data safe?",
      a: "Yes. Your conversations are private and encrypted. We do not share your data with anyone. You can request deletion of your data at any time.",
    },
    {
      q: "How much does it cost?",
      a: "MindBridge is currently 100% free. There is no charge during the MVP phase.",
    },
    {
      q: "Do voice notes work?",
      a: "Yes! You can send Marathi voice notes. MindBridge uses Whisper AI for speech recognition and responds with both text and voice.",
    },
    {
      q: "Can I talk in English or Hinglish?",
      a: "Absolutely. You can speak in Marathi, Hinglish, or English — MindBridge naturally adapts to your language style.",
    },
    {
      q: "Who is MindBridge for?",
      a: "MindBridge is designed for 16–30 year olds in Maharashtra — students, job seekers, and young professionals facing exam stress, career anxiety, loneliness, or family pressure.",
    },
    {
      q: "What happens if I'm in crisis?",
      a: "MindBridge has a built-in crisis detection system. If it detects signs of extreme distress, it immediately provides a grounding response and connects you with trained helplines like iCall and Vandrevala Foundation.",
    },
  ];

  return (
    <section className="section" id="faq">
      <div className="container">
        <div className="section-header">
          <div className="section-label">FAQ</div>
          <h2 className="section-title">
            Frequently Asked{" "}
            <span className="gradient-text">Questions</span>
          </h2>
        </div>

        <div className="faq-list">
          {faqs.map((faq, i) => (
            <div
              key={i}
              className={`faq-item ${openIndex === i ? "open" : ""}`}
            >
              <button
                className="faq-question"
                onClick={() => setOpenIndex(openIndex === i ? null : i)}
              >
                {faq.q}
                <span className="faq-chevron">▼</span>
              </button>
              <div className="faq-answer">{faq.a}</div>
            </div>
          ))}
        </div>
      </div>
    </section>
  );
}

/* ── CTA ── */
function FinalCTA() {
  return (
    <section className="section" style={{ textAlign: "center" }}>
      <div className="container">
        <h2 className="section-title" style={{ marginBottom: "1rem" }}>
          Talk to <span className="gradient-text">MindBridge</span> Today
        </h2>
        <p
          className="section-desc"
          style={{ maxWidth: 500, margin: "0 auto 2rem" }}
        >
          Send &quot;Hi&quot; on WhatsApp. No app to install. No form to fill
          out. Just talk. 🧡
        </p>
        <a
          href="https://wa.me/919999999999?text=Hi%20MindBridge!"
          className="btn btn-primary"
          style={{ fontSize: "1.1rem", padding: "1.1rem 2.5rem" }}
        >
          💬 Get Started on WhatsApp — Free
        </a>
      </div>
    </section>
  );
}

/* ── Footer ── */
function Footer() {
  return (
    <footer className="footer">
      <div className="container">
        <p className="footer-disclaimer">
          ⚠️ MindBridge is not therapy, medical advice, or psychiatric
          treatment. It is an emotional support companion. For serious mental
          health concerns, please seek professional help.
        </p>
        <div className="footer-links">
          <a href="#">Privacy Policy</a>
          <a href="#">Terms of Service</a>
          <a href="#safety">Crisis Support</a>
        </div>
        <p className="footer-copy">
          © 2026 MindBridge Marathi. Made with 🧡 for Maharashtra.
        </p>
      </div>
    </footer>
  );
}

/* ── Page ── */
export default function Home() {
  return (
    <main>
      <Nav />
      <Hero />
      <Problem />
      <Features />
      <ChatDemo />
      <HowItWorks />
      <WhyMindBridge />
      <Testimonials />
      <Safety />
      <FAQ />
      <FinalCTA />
      <Footer />
    </main>
  );
}
