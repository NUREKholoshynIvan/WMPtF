import { usePlayer } from '../context/PlayerContext';
import { useAuth } from '../context/AuthContext';
import api from '../api';
import './TrackCard.css';

export default function TrackCard({ track, onDelete, playlists, onAddToPlaylist }) {
  const { play, current, playing } = usePlayer();
  const { user } = useAuth();
  const isActive = current?.id === track.id;

  async function handleDelete() {
    if (!window.confirm('Видалити трек?')) return;
    await api.delete(`/tracks/${track.id}`);
    onDelete(track.id);
  }

  return (
    <div className={`track-card ${isActive ? 'track-card--active' : ''}`}>
      <button className="track-card__play" onClick={() => play(track)}>
        {isActive && playing ? '⏸' : '▶'}
      </button>
      <div className="track-card__info">
        <span className="track-card__title">{track.title}</span>
        <span className="track-card__meta">{track.artist} {track.album ? `• ${track.album}` : ''}</span>
      </div>
      <span className="track-card__genre">{track.genre}</span>
      <span className="track-card__plays">▶ {track.plays}</span>
      <div className="track-card__actions">
        <a href={`/api/tracks/${track.id}/download`} className="btn btn-sm" title="Завантажити">⬇</a>
        {playlists?.length > 0 && (
          <select className="btn btn-sm" onChange={e => { if(e.target.value) onAddToPlaylist(track.id, e.target.value); e.target.value=''; }}>
            <option value="">+ Плейлист</option>
            {playlists.map(p => <option key={p.id} value={p.id}>{p.name}</option>)}
          </select>
        )}
        {user && track.uploadedBy === user.id && (
          <button className="btn btn-sm btn-danger" onClick={handleDelete}>✕</button>
        )}
      </div>
    </div>
  );
}
