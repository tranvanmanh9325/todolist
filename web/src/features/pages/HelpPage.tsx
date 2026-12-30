import { useI18n } from '../../i18n';

const links = [
  ['Facebook', '/facebook-icon.svg', 'https://www.facebook.com/manh090305'],
  ['GitHub', '/github-icon.svg', 'https://github.com/tranvanmanh9325'],
  ['LinkedIn', '/linkedin-icon.svg', 'https://www.linkedin.com/in/mannh090305/'],
  ['TikTok', '/tiktok-icon.svg', 'https://www.tiktok.com/@tranvanmanh935'],
  ['YouTube', '/youtube-icon.svg', 'https://www.youtube.com/@tranvanmanhofficial'],
  ['Gmail', '/gmail-icon.svg', 'mailto:tranvanmanh9032005@gmail.com?subject=To-Do%20List'],
] as const;

const colors = ['#4285f4', '#ea4335', '#fbbc05', '#34a853'];

export function HelpPage() {
  const { t } = useI18n();
  return (
    <section className="page help card">
      <header><h1>{t('help.title')}</h1></header>
      <img className="avatar-large" src="/avatar.jpg" alt="" />
      <p className="author" aria-label="Trần Văn Mạnh">
        {[...'Trần Văn Mạnh'].map((letter, i) => <span key={i} aria-hidden="true" style={{ color: colors[i % colors.length] }}>{letter}</span>)}
      </p>
      <p className="muted">{t('help.hint')}</p>
      <ul className="shortcuts">
        {links.map(([name, icon, href]) => (
          <li key={name}>
            <a href={href} target="_blank" rel="noreferrer" className="glass spot"><img src={icon} alt="" /><span>{name}</span></a>
          </li>
        ))}
      </ul>
      <p className="muted small">© Trần Văn Mạnh · Hà Nội</p>
    </section>
  );
}
