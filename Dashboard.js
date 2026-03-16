import React, { useState, useEffect } from 'react';
import { Row, Col, Card, Spinner } from 'react-bootstrap';
import { 
  FaBook, FaUsers, FaShoppingCart, FaExclamationTriangle,
  FaArrowUp, FaArrowDown 
} from 'react-icons/fa';
import { Line, Bar, Doughnut } from 'react-chartjs-2';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  BarElement,
  Title,
  Tooltip,
  Legend,
  ArcElement
} from 'chart.js';
import axios from 'axios';
import { toast } from 'react-toastify';

ChartJS.register(
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  BarElement,
  Title,
  Tooltip,
  Legend,
  ArcElement
);

const Dashboard = () => {
  const [loading, setLoading] = useState(true);
  const [stats, setStats] = useState({
    livres: { total: 0, disponibles: 0 },
    utilisateurs: { total: 0, etudiants: 0, professeurs: 0 },
    emprunts: { total: 0, encours: 0, retards: 0 }
  });
  const [recentEmprunts, setRecentEmprunts] = useState([]);
  const [topLivres, setTopLivres] = useState([]);

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    try {
      setLoading(true);
      
      // Récupérer les statistiques
      const [livresStats, utilisateursStats, empruntsStats, empruntsRecents] = await Promise.all([
        axios.get('http://localhost:8081/api/livres/statistiques'),
        axios.get('http://localhost:8082/api/utilisateurs/statistiques'),
        axios.get('http://localhost:8083/api/emprunts/statistiques'),
        axios.get('http://localhost:8083/api/emprunts')
      ]);

      setStats({
        livres: livresStats.data,
        utilisateurs: utilisateursStats.data,
        emprunts: empruntsStats.data
      });

      setRecentEmprunts(empruntsRecents.data.slice(0, 5));
      
    } catch (error) {
      toast.error('Erreur lors du chargement des données');
      console.error(error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="text-center mt-5">
        <Spinner animation="border" variant="primary" />
        <p className="mt-2">Chargement des données...</p>
      </div>
    );
  }

  // Données pour les graphiques
  const lineChartData = {
    labels: ['Lun', 'Mar', 'Mer', 'Jeu', 'Ven', 'Sam', 'Dim'],
    datasets: [
      {
        label: 'Emprunts',
        data: [12, 19, 15, 17, 14, 13, 8],
        borderColor: 'rgb(75, 192, 192)',
        backgroundColor: 'rgba(75, 192, 192, 0.2)',
      }
    ]
  };

  const barChartData = {
    labels: ['Informatique', 'Mathématiques', 'Physique', 'Littérature', 'Histoire'],
    datasets: [
      {
        label: 'Nombre de livres',
        data: [45, 38, 32, 28, 25],
        backgroundColor: 'rgba(54, 162, 235, 0.5)',
      }
    ]
  };

  const doughnutData = {
    labels: ['Disponibles', 'Empruntés'],
    datasets: [
      {
        data: [stats.livres.disponibles, stats.livres.total - stats.livres.disponibles],
        backgroundColor: ['#36A2EB', '#FF6384'],
        hoverBackgroundColor: ['#36A2EB', '#FF6384']
      }
    ]
  };

  return (
    <div className="dashboard">
      <h2 className="mb-4">Tableau de bord</h2>
      
      {/* KPI Cards */}
      <Row className="mb-4">
        <Col md={3}>
          <Card className="text-white bg-primary">
            <Card.Body>
              <div className="d-flex justify-content-between align-items-center">
                <div>
                  <h6 className="card-title">Livres</h6>
                  <h2>{stats.livres.total}</h2>
                  <small>{stats.livres.disponibles} disponibles</small>
                </div>
                <FaBook size={40} className="opacity-50" />
              </div>
            </Card.Body>
          </Card>
        </Col>
        
        <Col md={3}>
          <Card className="text-white bg-success">
            <Card.Body>
              <div className="d-flex justify-content-between align-items-center">
                <div>
                  <h6 className="card-title">Utilisateurs</h6>
                  <h2>{stats.utilisateurs.total}</h2>
                  <small>{stats.utilisateurs.etudiants} étudiants</small>
                </div>
                <FaUsers size={40} className="opacity-50" />
              </div>
            </Card.Body>
          </Card>
        </Col>
        
        <Col md={3}>
          <Card className="text-white bg-info">
            <Card.Body>
              <div className="d-flex justify-content-between align-items-center">
                <div>
                  <h6 className="card-title">Emprunts en cours</h6>
                  <h2>{stats.emprunts.empruntsEnCours}</h2>
                  <small>Total: {stats.emprunts.totalEmprunts}</small>
                </div>
                <FaShoppingCart size={40} className="opacity-50" />
              </div>
            </Card.Body>
          </Card>
        </Col>
        
        <Col md={3}>
          <Card className="text-white bg-warning">
            <Card.Body>
              <div className="d-flex justify-content-between align-items-center">
                <div>
                  <h6 className="card-title">Retards</h6>
                  <h2>{stats.emprunts.empruntsEnRetard}</h2>
                  <small>Pénalités: {stats.emprunts.totalPenalites} FCFA</small>
                </div>
                <FaExclamationTriangle size={40} className="opacity-50" />
              </div>
            </Card.Body>
          </Card>
        </Col>
      </Row>

      {/* Graphiques */}
      <Row className="mb-4">
        <Col md={6}>
          <Card>
            <Card.Header>
              <h5 className="mb-0">Tendance des emprunts</h5>
            </Card.Header>
            <Card.Body>
              <Line data={lineChartData} />
            </Card.Body>
          </Card>
        </Col>
        
        <Col md={6}>
          <Card>
            <Card.Header>
              <h5 className="mb-0">Répartition par catégorie</h5>
            </Card.Header>
            <Card.Body>
              <Bar data={barChartData} />
            </Card.Body>
          </Card>
        </Col>
      </Row>

      <Row>
        <Col md={4}>
          <Card>
            <Card.Header>
              <h5 className="mb-0">Disponibilité des livres</h5>
            </Card.Header>
            <Card.Body>
              <div style={{ height: '250px' }}>
                <Doughnut data={doughnutData} />
              </div>
            </Card.Body>
          </Card>
        </Col>
        
        <Col md={8}>
          <Card>
            <Card.Header>
              <h5 className="mb-0">Derniers emprunts</h5>
            </Card.Header>
            <Card.Body>
              <div className="table-responsive">
                <table className="table table-sm">
                  <thead>
                    <tr>
                      <th>Livre</th>
                      <th>Utilisateur</th>
                      <th>Date emprunt</th>
                      <th>Retour prévu</th>
                      <th>Statut</th>
                    </tr>
                  </thead>
                  <tbody>
                    {recentEmprunts.map(emprunt => (
                      <tr key={emprunt.id}>
                        <td>{emprunt.titreLivre}</td>
                        <td>{emprunt.nomUtilisateur}</td>
                        <td>{emprunt.dateEmprunt}</td>
                        <td>{emprunt.dateRetourPrevue}</td>
                        <td>
                          <span className={`badge bg-${
                            emprunt.statut === 'EN_COURS' ? 'warning' :
                            emprunt.statut === 'RETOURNE' ? 'success' : 'danger'
                          }`}>
                            {emprunt.statut}
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </Card.Body>
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default Dashboard;