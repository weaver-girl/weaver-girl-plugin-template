import { Suspense, lazy, useEffect, useState } from "react";
import { Link, Navigate, Route, Routes, useLocation } from "react-router-dom";
import { RouteMeta } from "./components/RouteMeta";
import { MotionField, ScrollThread, BrandMark } from "./components/Motion";
import { SiteFooter } from "./components/SiteFooter";
import { MAIN_SITE_URL, REPO_URL } from "./data/content";
import { HomePage } from "./pages/HomePage";

// The landing page ships eagerly; the other routes split so a visitor who only
// reads the overview does not download the tables and tabs.
const ContractPage = lazy(() =>
  import("./pages/ContractPage").then((m) => ({ default: m.ContractPage })),
);
const JoinPointsPage = lazy(() =>
  import("./pages/JoinPointsPage").then((m) => ({ default: m.JoinPointsPage })),
);
const GuidePage = lazy(() => import("./pages/GuidePage").then((m) => ({ default: m.GuidePage })));
const ExtensionsPage = lazy(() =>
  import("./pages/ExtensionsPage").then((m) => ({ default: m.ExtensionsPage })),
);
const RecipesPage = lazy(() =>
  import("./pages/RecipesPage").then((m) => ({ default: m.RecipesPage })),
);
const DocsPage = lazy(() => import("./pages/DocsPage").then((m) => ({ default: m.DocsPage })));

const NAV = [
  { key: "/", label: "概览" },
  { key: "/contract", label: "契约" },
  { key: "/join-points", label: "接入点" },
  { key: "/guide", label: "开发指南" },
  { key: "/extensions", label: "扩展点" },
  { key: "/recipes", label: "配方" },
  { key: "/docs", label: "手册" },
];

/** A 2px thread of clay across the top of the page: reading progress. */
function ScrollProgress() {
  const [progress, setProgress] = useState(0);

  useEffect(() => {
    let frame = 0;
    const update = () => {
      frame = 0;
      const max = document.documentElement.scrollHeight - window.innerHeight;
      setProgress(max > 0 ? Math.min(1, Math.max(0, window.scrollY / max)) : 0);
    };
    const onScroll = () => {
      if (!frame) frame = requestAnimationFrame(update);
    };
    update();
    window.addEventListener("scroll", onScroll, { passive: true });
    window.addEventListener("resize", onScroll);
    return () => {
      window.removeEventListener("scroll", onScroll);
      window.removeEventListener("resize", onScroll);
      if (frame) cancelAnimationFrame(frame);
    };
  }, []);

  return <ScrollThread progress={progress} />;
}

export default function App() {
  const { pathname, hash: rawHash } = useLocation();
  const [open, setOpen] = useState(false);
  const [scrolled, setScrolled] = useState(false);
  // Pages serves /guide/ from guide/index.html; normalize the trailing slash so
  // the nav still highlights the current section on a direct visit.
  const normalized = pathname.length > 1 && pathname.endsWith("/") ? pathname.slice(0, -1) : pathname;
  const current = NAV.some((item) => item.key === normalized) ? normalized : "/";
  const hash = rawHash.slice(1);

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 4);
    onScroll();
    window.addEventListener("scroll", onScroll, { passive: true });
    return () => window.removeEventListener("scroll", onScroll);
  }, []);

  // Reset scroll between routes so a link at the bottom of one page never opens
  // the next half-way down; keep in-page anchors working.
  useEffect(() => {
    const target = hash ? document.getElementById(hash) : null;
    if (target) {
      target.scrollIntoView({ block: "start" });
      if (hash === "main") {
        window.history.replaceState(null, "", window.location.pathname + window.location.search);
      }
    } else {
      window.scrollTo(0, 0);
    }
  }, [pathname, hash]);

  useEffect(() => {
    const onResize = () => setOpen(false);
    window.addEventListener("resize", onResize);
    return () => window.removeEventListener("resize", onResize);
  }, []);

  return (
    <MotionField>
      <RouteMeta />
      <ScrollProgress />
      <header className={scrolled ? "nav scrolled" : "nav"}>
        <a
          className="skip-link"
          href="#main"
          onClick={(event) => {
            event.preventDefault();
            document.getElementById("main")?.focus();
          }}
        >
          跳到正文
        </a>
        <Link to="/" className="brand" onClick={() => setOpen(false)}>
          <BrandMark size={20} />
          <span>plugin template</span>
        </Link>
        <nav className={open ? "nav-links open" : "nav-links"}>
          {NAV.map((item) => (
            <Link
              key={item.key}
              to={item.key}
              className={item.key === current ? "active" : undefined}
              onClick={() => setOpen(false)}
            >
              {item.label}
            </Link>
          ))}
        </nav>
        <div className="nav-actions">
          <a className="nav-back" href={MAIN_SITE_URL} target="_blank" rel="noreferrer">
            <span aria-hidden="true">←</span>
            <span className="nav-back-text">主站</span>
          </a>
          <a className="nav-github" href={REPO_URL} target="_blank" rel="noreferrer">
            <svg width="15" height="15" viewBox="0 0 16 16" aria-hidden="true" fill="currentColor">
              <path d="M6.5 1.2C3.2 1.6.8 4.4.8 7.8c0 2.8 1.8 5.2 4.3 6 .3.1.4-.1.4-.3v-1c-1.8.4-2.1-.9-2.1-.9-.3-.7-.7-.9-.7-.9-.6-.4 0-.4 0-.4.6 0 1 .6 1 .6.6 1 1.5.7 1.9.5.1-.4.2-.7.4-.9-1.4-.2-2.9-.7-2.9-3.2 0-.7.2-1.3.6-1.7-.1-.2-.3-.8.1-1.7 0 0 .5-.2 1.8.7.5-.1 1.1-.2 1.6-.2.5 0 1.1.1 1.6.2 1.3-.9 1.8-.7 1.8-.7.4.9.1 1.5.1 1.7.4.4.6 1 .6 1.7 0 2.5-1.5 3-2.9 3.2.2.2.4.6.4 1.3v1.9c0 .2.4.3.4.3 2.5-.8 4.3-3.2 4.3-6C15.2 4.4 12.8 1.6 9.5 1.2z" />
            </svg>
            <span className="nav-github-text">源码</span>
          </a>
          <Link to="/guide" className="nav-cta">
            开始开发
          </Link>
          <button className="nav-toggle" onClick={() => setOpen((v) => !v)} aria-expanded={open}>
            菜单
          </button>
        </div>
      </header>

      <main className="page" id="main" tabIndex={-1}>
        <Suspense fallback={<div className="route-loading" role="status">正在加载…</div>}>
          <div className="route-body" key={pathname}>
            <Routes>
              <Route path="/" element={<HomePage />} />
              <Route path="/contract" element={<ContractPage />} />
              <Route path="/join-points" element={<JoinPointsPage />} />
              <Route path="/guide" element={<GuidePage />} />
              <Route path="/extensions" element={<ExtensionsPage />} />
              <Route path="/recipes" element={<RecipesPage />} />
              <Route path="/docs" element={<DocsPage />} />
              <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
          </div>
        </Suspense>
      </main>

      <SiteFooter />
    </MotionField>
  );
}
