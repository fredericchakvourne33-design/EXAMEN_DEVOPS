import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import 'bootstrap/dist/css/bootstrap.min.css';
import './App.css';

// Composants
import Navigation from './components/Navigation';
import Dashboard from './components/Dashboard';
import LivresList from './components/LivresList';
import LivreForm from './components/LivreForm';
import UtilisateursList from './components/UtilisateursList';
import UtilisateurForm from './components/UtilisateurForm';
import EmpruntsList from './components/EmpruntsList';
import NouvelEmprunt from './components/NouvelEmprunt';
import Statistiques from './components/Statistiques';

function App() {
  return (
    <Router>
      <div className="App">
        <Navigation />
        <div className="container-fluid mt-3">
          <Routes>
            <Route path="/" element={<Navigate to="/dashboard" />} />
            <Route path="/dashboard" element={<Dashboard />} />
            
            {/* Routes Livres */}
            <Route path="/livres" element={<LivresList />} />
            <Route path="/livres/ajouter" element={<LivreForm />} />
            <Route path="/livres/modifier/:id" element={<LivreForm />} />
            
            {/* Routes Utilisateurs */}
            <Route path="/utilisateurs" element={<UtilisateursList />} />
            <Route path="/utilisateurs/ajouter" element={<UtilisateurForm />} />
            <Route path="/utilisateurs/modifier/:id" element={<UtilisateurForm />} />
            
            {/* Routes Emprunts */}
            <Route path="/emprunts" element={<EmpruntsList />} />
            <Route path="/emprunts/nouveau" element={<NouvelEmprunt />} />
            
            {/* Statistiques */}
            <Route path="/statistiques" element={<Statistiques />} />
          </Routes>
        </div>
      </div>
    </Router>
  );
}

export default App;