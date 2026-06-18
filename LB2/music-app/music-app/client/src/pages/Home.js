import { useState, useEffect } from 'react';
import api from '../api';
import TrackCard from '../components/TrackCard';
import { usePlayer } from '../context/PlayerContext';
import { useAuth } from '../context/AuthContext';
import './Home.css';

export default function Home() {
  const [tracks, setTracks]   = useState([]);
  const [genres, setGenres]   = useState([]);
  const [playlists, setPlaylists] = useState([]);
  const [genre, setGenre]     = useState('');
  const [search, setSearch]   = useState('');
  const [selected, setSelected] = useState(null);
  const [reviews, setReviews] = useState([]);
  const [reviewText, setReviewText] = useState('');
  const [reviewRating, setReviewRating] = useState(5);
  const { setQueue } = usePlayer();
  const { user } = useAuth();

  useEffect(() => {
    api.get('/tracks/genres').then(r => setGenres(r.data));
  }, []);

  useEffect(() => {
    api.get('/tracks', { params: { genre, search } }).then(r => {
      setTracks(r.data);
      setQueue(r.data);
    });
  }, [genre, search]);

  useEffect(() => {
    if (user) api.get('/playlists').then(r => setPlaylists(r.data));
  }, [user]);

  useEffect(() => {
    if (selected) api.get(`/reviews/track/${selected.id}`).then(r => setReviews(r.data));
  }, [selected]);

  function handleDelete(id) { setTracks(t => t.filter(x => x.id !== id)); }

  async function addToPlaylist(trackId, playlistId) {
    await api.post(`/playlists/${playlistId}/tracks`, { trackId });
    alert('Додано до плейлиста!');
  }

  async function submitReview() {
    try {
      const r = await api.post('/reviews', { trackId: selected.id, text: reviewText, rating: reviewRating });
      setReviews(prev => [...prev, r.data]);
      setReviewText('');
    } catch(e) { alert(e.response?.data?.error || 'Помилка'); }
  }

  async function deleteReview(id) {
    await api.delete(`/reviews/${id}`);
    setReviews(r => r.filter(x => x.id !== id));
  }

  const avgRating = reviews.length
    ? (reviews.reduce((s,r) => s + r.rating, 0) / reviews.length).toFixed(1)
    : null;

  return (
    <div className="home">
      <div className="home__main">
        <div className="home__filters">
          <input className="home__search" placeholder="🔍 Пошук треків..." value={search} onChange={e => setSearch(e.target.value)} />
          <div className="home__genres">
            <button className={`genre-btn ${!genre ? 'active' : ''}`} onClick={() => setGenre('')}>Всі</button>
            {genres.map(g => (
              <button key={g} className={`genre-btn ${genre === g ? 'active' : ''}`} onClick={() => setGenre(g)}>{g}</button>
            ))}
          </div>
        </div>

        <div className="home__tracks">
          {tracks.length === 0 && <p className="empty">Треків не знайдено</p>}
          {tracks.map(t => (
            <div key={t.id} onClick={() => setSelected(t)} style={{cursor:'pointer'}}>
              <TrackCard track={t} onDelete={handleDelete} playlists={playlists} onAddToPlaylist={addToPlaylist} />
            </div>
          ))}
        </div>
      </div>

      {selected && (
        <div className="home__sidebar">
          <button className="sidebar__close" onClick={() => setSelected(null)}>✕</button>
          <h3>{selected.title}</h3>
          <p className="sidebar__artist">{selected.artist} • {selected.genre}</p>
          {avgRating && <p className="sidebar__rating">⭐ {avgRating} ({reviews.length} відгуків)</p>}

          <h4 style={{margin:'16px 0 8px',color:'#aaa',fontSize:'13px'}}>ВІДГУКИ</h4>
          <div className="reviews">
            {reviews.length === 0 && <p className="empty">Ще немає відгуків</p>}
            {reviews.map(r => (
              <div key={r.id} className="review">
                <div className="review__header">
                  <span className="review__user">{r.username}</span>
                  <span className="review__stars">{'⭐'.repeat(r.rating)}</span>
                  {user?.id === r.userId && <button className="btn btn-sm btn-danger" onClick={() => deleteReview(r.id)}>✕</button>}
                </div>
                <p className="review__text">{r.text}</p>
              </div>
            ))}
          </div>

          {user && (
            <div className="review-form">
              <h4 style={{color:'#aaa',fontSize:'13px',marginBottom:'8px'}}>ЗАЛИШИТИ ВІДГУК</h4>
              <div style={{display:'flex',gap:'6px',marginBottom:'8px'}}>
                {[1,2,3,4,5].map(n => (
                  <button key={n} className={`star-btn ${reviewRating >= n ? 'active' : ''}`} onClick={() => setReviewRating(n)}>⭐</button>
                ))}
              </div>
              <textarea className="review-form__text" rows={3} placeholder="Ваш відгук..." value={reviewText} onChange={e => setReviewText(e.target.value)} />
              <button className="btn btn-primary" style={{width:'100%',marginTop:'8px'}} onClick={submitReview}>Надіслати</button>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
