import { useState, useEffect } from "react";
import { Link, useParams } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import * as editionsApi from "../api/editions";
import * as favoritesApi from "../api/favorites";
import type { Edition, Article } from "../types";

const renderMarkdown = (md: string) => {
  if (!md) return ""
  let html = md
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
  const lines = html.split("\n")
  const out: string[] = []
  let inList = false
  for (let i = 0; i < lines.length; i++) {
    const line = lines[i]
    if (/^### (.+)/.test(line)) {
      if (inList) { out.push("</ul>"); inList = false }
      out.push(`<h4>${line.replace(/^### /, "")}</h4>`)
    } else if (/^## (.+)/.test(line)) {
      if (inList) { out.push("</ul>"); inList = false }
      out.push(`<h3>${line.replace(/^## /, "")}</h3>`)
    } else if (/^# (.+)/.test(line)) {
      if (inList) { out.push("</ul>"); inList = false }
      out.push(`<h2>${line.replace(/^# /, "")}</h2>`)
    } else if (/^-{3,}$/.test(line)) {
      if (inList) { out.push("</ul>"); inList = false }
      out.push("<hr>")
    } else if (/^[-*] (.+)/.test(line)) {
      if (!inList) { out.push("<ul>"); inList = true }
      out.push(`<li>${line.replace(/^[-*] /, "")}</li>`)
    } else if (/^\s*$/.test(line)) {
      if (inList) { out.push("</ul>"); inList = false }
    } else {
      if (inList) { out.push("</ul>"); inList = false }
      const processed = line.replace(/\*\*(.+?)\*\*/g, "<strong>$1</strong>")
      out.push(`<p>${processed}</p>`)
    }
  }
  if (inList) out.push("</ul>")
  return out.join("\n")
}

const EditionDetails = () => {
  const { id } = useParams<{ id: string }>();
  const { user } = useAuth();
  const [activeTab, setActiveTab] = useState("description");
  const [edition, setEdition] = useState<Edition | null>(null);
  const [articles, setArticles] = useState<Article[]>([]);
  const [tags, setTags] = useState<string[]>([]);
  const [loading, setLoading] = useState(true);
  const [isFav, setIsFav] = useState(false);
  const [favLoading, setFavLoading] = useState(false);

  const numId = Number(id);

  useEffect(() => {
    window.scrollTo(0, 0);

    const fetchData = async () => {
      setLoading(true);
      try {
        const [ed, arts, tgs] = await Promise.all([
          editionsApi.getById(numId),
          editionsApi.listArticles(numId).catch(() => [] as Article[]),
          editionsApi.listTags(numId).catch(() => [] as string[]),
        ]);
        setEdition(ed);
        setArticles(arts);
        setTags(tgs);
      } catch {
        setEdition(null);
        setArticles([]);
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, [id, numId]);

  useEffect(() => {
    if (loading) return;

    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("visible");
          }
        });
      },
      { threshold: 0.1 },
    );
    document.querySelectorAll(".reveal").forEach((el) => observer.observe(el));
    return () => observer.disconnect();
  }, [id, numId, loading]);

  useEffect(() => {
    if (!user || user.role !== "reader") return;
    favoritesApi.list({ page: 0, size: 200 }).then((res) => {
      setIsFav(res.data.some((e) => e.id === numId));
    }).catch(() => {});
  }, [user, numId]);

  const canAccessFlipbook = edition?.isFree !== false;

  const handlePurchase = () => {
    if (!user) return;
    alert('Sistema de pagamento será implementado em breve.');
  };

  const handleToggleFav = async () => {
    if (!user || user.role !== "reader") return;
    setFavLoading(true);
    try {
      if (isFav) {
        await favoritesApi.remove(numId);
        setIsFav(false);
      } else {
        await favoritesApi.add(numId);
        setIsFav(true);
      }
    } catch {
      // silently fail
    } finally {
      setFavLoading(false);
    }
  };

  if (loading) {
    return (
      <main className="ed">
        <div className="container ed__not-found">
          <div className="system-log" style={{ maxWidth: 600, margin: "120px auto" }}>
            <div className="system-log__header">
              <span className="system-log__prompt">user@fittel:~$</span>
              <span className="system-log__cmd">fetch --id={id}</span>
            </div>
            <div className="system-log__body">
              <p style={{ color: "var(--text-tertiary)", fontFamily: "var(--font-mono)", fontSize: "0.9rem" }}>
                [LOADING] A carregar edição...
              </p>
            </div>
          </div>
        </div>
      </main>
    );
  }

  if (!edition) {
    return (
      <main className="ed">
        <div className="container ed__not-found">
          <div className="system-log" style={{ maxWidth: 600, margin: "120px auto" }}>
            <div className="system-log__header">
              <span className="system-log__prompt">user@fittel:~$</span>
              <span className="system-log__cmd">fetch --id={id}</span>
            </div>
            <div className="system-log__body">
              <p style={{ color: "#EF4444", fontFamily: "var(--font-mono)", fontSize: "0.9rem" }}>
                [ERROR] Edition not found. No payload matching ID "{id}".
              </p>
              <Link to="/" className="log-action" style={{ marginTop: 12, display: "inline-block" }}>
                ➔ [CMD: RETURN_TO_ARCHIVE]
              </Link>
            </div>
          </div>
        </div>
      </main>
    );
  }

  return (
    <main className="ed">
      <section className="ed-hero">
        <div className="ed-hero__inner container">
          <div className="ed-hero__cover-col reveal">
            <div className="ed-hero__cover-frame">
              <img
                src={edition.cover}
                alt={edition.title}
                className="ed-hero__cover-img"
              />
            </div>
            <div className="ed-hero__cover-meta">
              <span className="ed-hero__vol">FITITEL Nº {edition.vol}</span>
              <span className="ed-hero__page-count">
                {edition.date?.toUpperCase()} • {edition.pages} PÁGINAS
              </span>
            </div>
          </div>

          <div className="ed-hero__info-col reveal reveal-delay-1">
            <h1 className="ed-hero__title">
              {edition.subtitle || edition.title}
              <span className="log-cursor">_</span>
            </h1>
            <p className="ed-hero__desc">{edition.description}</p>

            {tags.length > 0 && (
              <div className="ed-hero__tags">
                {tags.map((tag, i) => (
                  <span key={i} className="ed-hero__tag">{tag}</span>
                ))}
              </div>
            )}

            <div className="ed-hero__data-grid">
              <div className="ed-hero__data-item">
                <span className="ed-hero__data-key">Data de publicação</span>
                <span className="ed-hero__data-value">{edition.date}</span>
              </div>
              <div className="ed-hero__data-item">
                <span className="ed-hero__data-key">Editor-chefe</span>
                <span className="ed-hero__data-value">{edition.magazineName || 'FITITEL'}</span>
              </div>
              <div className="ed-hero__data-item">
                <span className="ed-hero__data-key">Idioma</span>
                <span className="ed-hero__data-value">Português</span>
              </div>
            </div>

            <div className="ed-hero__actions">
              {canAccessFlipbook && user ? (
                <Link to={`/edition/${id}/flipbook`} className="btn btn--primary ed-hero__btn-flip">
                  <svg width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><path d="M4 19.5A2.5 2.5 0 016.5 17H20" /><path d="M4 4.5A2.5 2.5 0 016.5 2H20v20H6.5A2.5 2.5 0 014 19.5v-15z" /></svg>
                  Ler edição em Flipbook
                </Link>
              ) : user && !edition.isFree ? (
                <button onClick={handlePurchase} className="btn btn--primary ed-hero__btn-flip">
                  <svg width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><path d="M12 5v14m-7-7h14" /></svg>
                  Comprar — {edition.price}
                </button>
              ) : canAccessFlipbook ? (
                <Link to={`/edition/${id}/flipbook`} className="btn btn--primary ed-hero__btn-flip">
                  <svg width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><path d="M4 19.5A2.5 2.5 0 016.5 17H20" /><path d="M4 4.5A2.5 2.5 0 016.5 2H20v20H6.5A2.5 2.5 0 014 19.5v-15z" /></svg>
                  Ler edição em Flipbook
                </Link>
              ) : (
                <Link to="/login" className="btn btn--primary ed-hero__btn-flip">
                  <svg width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><path d="M12 5v14m-7-7h14" /></svg>
                  Entrar para comprar
                </Link>
              )}
              <a href="#summary" className="btn btn--secondary ed-hero__btn-summary">
                <svg width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><path d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2" /><rect x="9" y="3" width="6" height="4" rx="2" /></svg>
                Ver sumário
              </a>
              {user?.role === "reader" && (
                <button onClick={handleToggleFav} disabled={favLoading} className={`btn ed-hero__btn-fav ${isFav ? "ed-hero__btn-fav--active" : ""}`} title={isFav ? "Remover dos favoritos" : "Adicionar aos favoritos"}>
                  <svg width="18" height="18" fill={isFav ? "currentColor" : "none"} stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><path d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" /></svg>
                </button>
              )}
              <div className="ed-hero__price">
                {edition.isFree ? (
                  <span className="ed-hero__price-free">GRÁTIS</span>
                ) : (
                  <span className="ed-hero__price-old">{edition.price}</span>
                )}
              </div>
            </div>
            {!edition.isFree && !user && (
              <p className="ed-hero__price-note">Faça login para comprar esta edição.</p>
            )}
          </div>
        </div>
      </section>

      <section className="ed-content">
        <div className="ed-content__inner container">
          <div className="ed-content__main">
            <div className="ed-tabs reveal">
              <button className={`ed-tabs__tab ${activeTab === "description" ? "ed-tabs__tab--active" : ""}`} onClick={() => setActiveTab("description")}>Descrição</button>
              <button className={`ed-tabs__tab ${activeTab === "index" ? "ed-tabs__tab--active" : ""}`} onClick={() => setActiveTab("index")}>Índice</button>
              <button className={`ed-tabs__tab ${activeTab === "technical" ? "ed-tabs__tab--active" : ""}`} onClick={() => setActiveTab("technical")}>Detalhes técnicos</button>
            </div>

            {activeTab === "description" && (
              <div className="ed-tab-panel reveal">
                <h3 className="ed-tab-panel__title">O que você encontra nesta edição</h3>
                <p className="ed-tab-panel__text">{edition.description}</p>
                {articles.length > 0 && (
                  <>
                    <h4 className="ed-tab-panel__subtitle">Principais artigos</h4>
                    <div className="ed-articles-log">
                      {articles.map((article, i) => (
                        <div key={article.id ?? i} className="ed-article-row">
                          <div className="ed-article-row__info">
                            <span className="ed-article-row__title">{article.title}</span>
                            <span className="ed-article-row__desc">{article.desc}</span>
                          </div>
                          <span className="ed-article-row__page">Pág. {article.page}</span>
                        </div>
                      ))}
                    </div>
                  </>
                )}
              </div>
            )}

            {activeTab === "index" && (
              <div className="ed-tab-panel reveal">
                <div className="system-log" style={{ marginTop: 0 }}>
                  <div className="system-log__header">
                    <span className="system-log__prompt">user@fittel:~$</span>
                    <span className="system-log__cmd">cat index.log --vol={edition.vol}</span>
                  </div>
                  <div className="system-log__body">
                    {articles.map((article, i) => (
                      <div key={article.id ?? i} className="system-log__entry">
                        <div className="system-log__meta">
                          <span className="log-timestamp">[PAGE_{String(article.page).padStart(3, "0")}]</span>
                          <span className="log-status log-status--success">READY</span>
                        </div>
                        <div className="system-log__content">
                          <h3 className="log-title">{article.title}</h3>
                          <p className="log-excerpt">{article.desc}</p>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            )}

            {activeTab === "technical" && (
              <div className="ed-tab-panel reveal">
                <div className="ed-tech-md"
                  dangerouslySetInnerHTML={{ __html: renderMarkdown(edition.technicalMd || '') }}
                />
              </div>
            )}
          </div>

          <aside className="ed-sidebar reveal reveal-delay-1">
            <div className="ed-sidebar__widget">
              <div className="ed-sidebar__widget-header">
                <svg width="20" height="20" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><path d="M4 19.5A2.5 2.5 0 016.5 17H20" /><path d="M4 4.5A2.5 2.5 0 016.5 2H20v20H6.5A2.5 2.5 0 014 19.5v-15z" /></svg>
                <span>Ler em Flipbook</span>
              </div>
              <p className="ed-sidebar__widget-text">Experimente a leitura interativa, com páginas que viram como uma revista física.</p>
              <img src={edition.cover} alt={edition.title} className="ed-sidebar__widget-cover" />
              {canAccessFlipbook && user ? (
                <Link to={`/edition/${id}/flipbook`} className="btn btn--primary ed-sidebar__widget-btn">Abrir Flipbook da revista</Link>
              ) : user && !edition.isFree ? (
                <button onClick={handlePurchase} className="btn btn--primary ed-sidebar__widget-btn">Comprar — {edition.price}</button>
              ) : canAccessFlipbook ? (
                <Link to={`/edition/${id}/flipbook`} className="btn btn--primary ed-sidebar__widget-btn">Abrir Flipbook da revista</Link>
              ) : (
                <Link to="/login" className="btn btn--primary ed-sidebar__widget-btn">Entrar para comprar</Link>
              )}
              <p className="ed-sidebar__widget-note">Leia no navegador sem precisar fazer download de nenhum ficheiro.</p>
            </div>
          </aside>
        </div>
      </section>
    </main>
  );
};

export default EditionDetails;
