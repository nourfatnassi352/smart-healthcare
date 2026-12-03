import { useState } from "react";
import PortailPatient from "./pages/PortailPatient";
import TableauDeBord from "./pages/TableauDeBord";
import EspaceAssurance from "./pages/EspaceAssurance";
import "./App.css";

const PAGES = {
  patient: "Portail patient",
  medecin: "Tableau de bord médecin",
  assurance: "Espace assurance",
};

export default function App() {
  const [page, setPage] = useState("patient");
  return (
    <div className="app">
      <header>
        <h1>Smart Healthcare</h1>
        <nav>
          {Object.entries(PAGES).map(([cle, titre]) => (
            <button key={cle} className={page === cle ? "actif" : ""} onClick={() => setPage(cle)}>
              {titre}
            </button>
          ))}
        </nav>
      </header>
      <main>
        {page === "patient" && <PortailPatient />}
        {page === "medecin" && <TableauDeBord />}
        {page === "assurance" && <EspaceAssurance />}
      </main>
    </div>
  );
}
