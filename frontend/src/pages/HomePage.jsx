import React, { useEffect, useState } from 'react';
import { checkBackendHealth } from '../services/api.js';

export default function HomePage() {
  const [backendStatus, setBackendStatus] = useState('checking');

  useEffect(() => {
    let active = true;

    checkBackendHealth()
      .then((data) => {
        if (active) {
          setBackendStatus(data?.status === 'UP' ? 'up' : 'down');
        }
      })
      .catch(() => {
        if (active) {
          setBackendStatus('down');
        }
      });

    return () => {
      active = false;
    };
  }, []);

  const statusLabel = {
    checking: 'Checking backend connection...',
    up: 'Backend connected (UP)',
    down: 'Backend not reachable',
  }[backendStatus];

  return (
    <section className="welcome-card">
      <p className="eyebrow">Kalinga Public School</p>
      <h1 className="title">Welcome to AdmitFlow</h1>
      <p className="subtitle">
        This is the initial project skeleton for the Kalinga Public School admission
        management system. Core features will be added in upcoming development phases.
      </p>
      <div className={`status-pill status-${backendStatus}`}>
        <span className="status-dot" aria-hidden="true" />
        <span>{statusLabel}</span>
      </div>
    </section>
  );
}
