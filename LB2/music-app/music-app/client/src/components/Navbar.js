import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import './Navbar.css';

export default function Navbar() {
  const { user, logout } = useAuth();
  const nav = useNavigate();

  function handleLogout() { logout(); nav('/login'); }

  return (
    <nav className="navbar">
      <Link to="/" className="navbar__logo">🎵 MusicApp</Link>
      <div className="navbar__links">
        <Link to="/">Треки</Link>
        {user && <Link to="/playlists">Плейлисти</Link>}
        {user && <Link to="/upload">Завантажити</Link>}
      </div>
      <div className="navbar__auth">
        {user ? (
          <>
            <Link to="/profile" className="navbar__user">👤 {user.username}</Link>
            <button className="btn btn-sm" onClick={handleLogout}>Вийти</button>
          </>
        ) : (
          <>
            <Link to="/login" className="btn btn-sm">Увійти</Link>
            <Link to="/register" className="btn btn-sm btn-primary">Реєстрація</Link>
          </>
        )}
      </div>
    </nav>
  );
}
