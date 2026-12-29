import React from 'react';
import { Outlet } from 'react-router-dom';
import Header from '../components/Header.jsx';

export default function Layout() {
  return (
    <div className="app-shell">
      <Header />
      <main className="main-content">
        <div className="container">
          <Outlet />
        </div>
      </main>
      <footer className="site-footer">
        <div className="container">
          <p>AdmitFlow &copy; {new Date().getFullYear()} Kalinga Public School</p>
        </div>
      </footer>
    </div>
  );
}
