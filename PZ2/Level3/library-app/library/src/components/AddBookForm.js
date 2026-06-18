import React, { useState } from 'react';
import './AddBookForm.css';

const GENRES = ['Роман', 'Фантастика', 'Детектив', 'Наукова', 'Історична', 'Поезія', 'Інше'];

function AddBookForm({ onAdd }) {
  const [title, setTitle] = useState('');
  const [author, setAuthor] = useState('');
  const [genre, setGenre] = useState('');

  function handleAdd() {
    if (!title.trim()) return;
    onAdd({ title: title.trim(), author: author.trim() || '—', genre: genre || 'Інше' });
    setTitle('');
    setAuthor('');
    setGenre('');
  }

  function handleKeyDown(e) {
    if (e.key === 'Enter') handleAdd();
  }

  return (
    <div className="add-form">
      <input
        className="add-form__input"
        type="text"
        placeholder="Назва книги"
        value={title}
        onChange={e => setTitle(e.target.value)}
        onKeyDown={handleKeyDown}
      />
      <input
        className="add-form__input"
        type="text"
        placeholder="Автор"
        value={author}
        onChange={e => setAuthor(e.target.value)}
        onKeyDown={handleKeyDown}
      />
      <select
        className="add-form__select"
        value={genre}
        onChange={e => setGenre(e.target.value)}
      >
        <option value="">Жанр</option>
        {GENRES.map(g => <option key={g}>{g}</option>)}
      </select>
      <button className="add-form__btn" onClick={handleAdd}>+ Додати</button>
    </div>
  );
}

export default AddBookForm;
