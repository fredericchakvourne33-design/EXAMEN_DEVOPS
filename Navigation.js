import React from 'react';
import { Navbar, Nav, Container, NavDropdown } from 'react-bootstrap';
import { Link, useNavigate } from 'react-router-dom';
import { 
  FaBook, FaUsers, FaShoppingCart, FaChartBar, 
  FaHome, FaSignOutAlt, FaUserCircle 
} from 'react-icons/fa';

const Navigation = () => {
  const navigate = useNavigate();
  const user = JSON.parse(localStorage.getItem('user') || '{}');

  const handleLogout = () => {
    localStorage.removeItem('user');
    localStorage.removeItem('token');
    navigate('/login');
  };

  return (
    <Navbar bg="primary" variant="dark" expand="lg" className="px-3">
      <Container fluid>
        <Navbar.Brand as={Link} to="/dashboard">
          <FaBook className="me-2" />
          Bibliothèque Numérique - DIT
        </Navbar.Brand>
        
        <Navbar.Toggle aria-controls="basic-navbar-nav" />
        
        <Navbar.Collapse id="basic-navbar-nav">
          <Nav className="me-auto">
            <Nav.Link as={Link} to="/dashboard">
              <FaHome className="me-1" /> Tableau de bord
            </Nav.Link>
            
            <NavDropdown title={<><FaBook className="me-1" /> Livres</>} id="livres-dropdown">
              <NavDropdown.Item as={Link} to="/livres">
                Liste des livres
              </NavDropdown.Item>
              <NavDropdown.Item as={Link} to="/livres/ajouter">
                Ajouter un livre
              </NavDropdown.Item>
            </NavDropdown>
            
            <NavDropdown title={<><FaUsers className="me-1" /> Utilisateurs</>} id="users-dropdown">
              <NavDropdown.Item as={Link} to="/utilisateurs">
                Liste des utilisateurs
              </NavDropdown.Item>
              <NavDropdown.Item as={Link} to="/utilisateurs/ajouter">
                Ajouter un utilisateur
              </NavDropdown.Item>
            </NavDropdown>
            
            <NavDropdown title={<><FaShoppingCart className="me-1" /> Emprunts</>} id="emprunts-dropdown">
              <NavDropdown.Item as={Link} to="/emprunts">
                Gestion des emprunts
              </NavDropdown.Item>
              <NavDropdown.Item as={Link} to="/emprunts/nouveau">
                Nouvel emprunt
              </NavDropdown.Item>
            </NavDropdown>
            
            <Nav.Link as={Link} to="/statistiques">
              <FaChartBar className="me-1" /> Statistiques
            </Nav.Link>
          </Nav>
          
          <Nav>
            <NavDropdown 
              title={<><FaUserCircle className="me-1" /> {user.nom || 'Utilisateur'}</>}
              id="user-dropdown"
              align="end"
            >
              <NavDropdown.Item onClick={handleLogout}>
                <FaSignOutAlt className="me-2" /> Déconnexion
              </NavDropdown.Item>
            </NavDropdown>
          </Nav>
        </Navbar.Collapse>
      </Container>
    </Navbar>
  );
};

export default Navigation;