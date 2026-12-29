import React from 'react';
import { Link } from 'react-router-dom';

export default function Header() {
  return (
    <header className="site-header">
      <div className="container header-inner">
        <Link to="/" className="brand">
          <span className="brand-name">AdmitFlow</span>
          <span className="brand-subtitle">Kalinga Public School</span>
        </Link>
        <nav className="nav">
          <Link to="/" className="nav-link">
            Home
          </Link>
        </nav>
      </div>
    </header>
  );
}
