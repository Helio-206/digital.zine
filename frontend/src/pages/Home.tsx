import { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import * as editionsApi from "../api/editions";
import type { Edition } from "../types";

const Home = () => {
  const [menuOpen, setMenuOpen] = useState(false);
  const [editions, setEditions] = useState<Edition[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    editionsApi.list({ page: 0, size: 20 }).then((res) => {
      setEditions(res.data || []);
    }).catch(() => {
      setEditions([]);
    }).finally(() => {
      setLoading(false);
    });
  }, []);

  useEffect(() => {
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
  }, [editions]);

  const closeMenu = () => setMenuOpen(false);

  const currentEdition = editions[0];
  const archive = editions.slice(1);

  return (
    <main>
      <section className="home-hero">
        <div className="home-hero__inner container">
          <div className="home-hero__text reveal">
            {currentEdition && (
              <p className="home-hero__masthead">
                Nº {currentEdition.vol} · {currentEdition.date}
              </p>
            )}
            <h1 className="home-hero__title">
              Inovação e Futuro Digital em Angola
            </h1>
            <p className="home-hero__standfirst">
              A revista de tecnologia e cultura digital angolana. Inteligência
              artificial, startups, dados abertos e a transformação que está a
              redefinir o continente.
            </p>
            <div className="home-hero__actions">
              {currentEdition ? (
                <Link
                  to={`/edition/${currentEdition.id}`}
                  className="home-btn home-btn--primary"
                >
                  Ler a edição actual
                </Link>
              ) : !loading && (
                <span className="home-btn home-btn--primary" style={{ opacity: 0.5, pointerEvents: 'none' }}>
                  Nenhuma edição disponível
                </span>
              )}
              <Link to="/login" className="home-btn home-btn--outline">
                Entrar
              </Link>
            </div>
          </div>
          <div className="home-hero__cover reveal reveal-delay-1">
            {currentEdition ? (
              <Link to={`/edition/${currentEdition.id}`}>
                <img
                  src={currentEdition.cover}
                  alt={`Capa — Nº ${currentEdition.vol}, ${currentEdition.title}`}
                  className="home-hero__cover-img"
                  width={380}
                  height={538}
                  loading="eager"
                />
              </Link>
            ) : (
              <img
                src="/images/hero-cover.png"
                alt="FITITEL"
                className="home-hero__cover-img"
                width={380}
                height={538}
                loading="eager"
              />
            )}
          </div>
        </div>
      </section>

      <section id="editions" className="home-archive">
        <div className="home-archive__inner container">
          <h2 className="home-archive__heading reveal">Arquivo</h2>
          {loading ? (
            <p className="reveal" style={{ color: 'var(--text-tertiary)', fontFamily: 'var(--font-mono)' }}>
              [CARREGANDO...]
            </p>
          ) : archive.length === 0 ? (
            <p className="reveal" style={{ color: 'var(--text-tertiary)', fontFamily: 'var(--font-mono)' }}>
              [EMPTY] Nenhuma edição encontrada.
            </p>
          ) : (
            <ul className="home-archive__list reveal" role="list">
              {archive.map((ed) => (
                <li key={ed.id} className="home-archive__row">
                  <Link
                    to={`/edition/${ed.id}`}
                    className="home-archive__row-inner"
                  >
                    <span className="home-archive__row-meta">
                      Nº {ed.vol} · {ed.date}
                    </span>
                    <span className="home-archive__row-body">
                      <span className="home-archive__row-title">{ed.title}</span>
                      <span className="home-archive__row-excerpt">
                        {ed.description}
                      </span>
                    </span>
                    <svg
                      className="home-archive__row-arrow"
                      width="18"
                      height="18"
                      fill="none"
                      stroke="currentColor"
                      strokeWidth="2"
                      viewBox="0 0 24 24"
                      aria-hidden="true"
                    >
                      <path d="M5 12h14M12 5l7 7-7 7" />
                    </svg>
                  </Link>
                </li>
              ))}
            </ul>
          )}
        </div>
      </section>

      <section id="about" className="home-about">
        <div className="home-about__inner container">
          <div className="home-about__content reveal">
            <h2 className="home-about__heading">Sobre a FITITEL</h2>
            <p className="home-about__text">
              A FITITEL é uma revista angolana focada na excelência em literacia
              tecnológica, inovação e pensamento digital. Acreditamos que o
              futuro não é algo que se espera, é algo que se constrói e molda.
            </p>
            <p className="home-about__text">
              Como a mais destacada publicação do género no nosso mercado, temos
              como missão documentar e incentivar os saltos de disrupção no
              continente, unindo líderes de pensamento a talentos emergentes.
            </p>
            <p className="home-about__provenance">2ª edição · Luanda, Angola</p>
          </div>
          <div className="home-about__image reveal reveal-delay-1">
            <img
              src="/images/about-fittel.png"
              alt="Equipa FITITEL"
              className="home-about__img"
              width={560}
              height={450}
              loading="lazy"
            />
          </div>
        </div>
      </section>

      <section className="home-close">
        <div className="home-close__inner container reveal">
          <p className="home-close__text">
            O futuro não é algo que se espera. É algo que se constrói.
          </p>
          <Link to="/login" className="home-btn home-btn--quiet">
            Começar a ler
          </Link>
        </div>
      </section>
    </main>
  );
};

export default Home;
