import { useEffect, useState } from "react";
import * as api from "../api";

const PATIENTS_FILTRES = `query Patients($filtre: FiltrePatients) {
  patients(filtre: $filtre) { id nom prenom serviceHospitalier pathologie niveauRisque }
}`;

const DOSSIER = `query Dossier($id: ID!) {
  patient(id: $id) {
    id nom prenom age pathologie niveauRisque
    constantes(dernieres: 3) { type valeur unite mesureLe }
    alertes(dernieres: 3) { type gravite valeur recueLe }
    traitementEnCours { medicament posologie }
    historiqueSoins(limit: 5) { date acte medecin }
  }
}`;

const FICHES = `query {
  fichesIntervention(dernieres: 10) {
    id gravite typeAlerte valeur couverture action referenceAction creeLe
    patient { nom prenom }
  }
}`;

export default function TableauDeBord() {
  const [service, setService] = useState("");
  const [risque, setRisque] = useState("");
  const [patients, setPatients] = useState([]);
  const [dossier, setDossier] = useState(null);
  const [fiches, setFiches] = useState([]);
  const [message, setMessage] = useState("");

  async function filtrer() {
    const filtre = {};
    if (service) filtre.serviceHospitalier = service;
    if (risque) filtre.niveauRisque = risque;
    try {
      const d = await api.graphql(PATIENTS_FILTRES, { filtre });
      setPatients(d.patients);
    } catch (e) {
      setMessage(e.message);
    }
  }

  async function ouvrirDossier(id) {
    try {
      const d = await api.graphql(DOSSIER, { id });
      setDossier(d.patient);
    } catch (e) {
      setMessage(e.message);
    }
  }

  // filtre au démarrage + rechargement des fiches toutes les 3 s
  useEffect(() => {
    filtrer();
    const charger = () =>
      api.graphql(FICHES).then((d) => setFiches(d.fichesIntervention)).catch((e) => setMessage(e.message));
    charger();
    const minuteur = setInterval(charger, 3000);
    return () => clearInterval(minuteur);
  }, []);

  return (
    <section>
      <h2>Tableau de bord médecin</h2>
      {message && <p className="message">{message}</p>}

      <div className="carte urgence">
        <h3>🚨 Fiches d'intervention d'urgence (mise à jour toutes les 3 s)</h3>
        <table>
          <thead><tr><th>Heure</th><th>Patient</th><th>Alerte</th><th>Gravité</th><th>Couverture</th><th>Action</th></tr></thead>
          <tbody>
            {fiches.map((f) => (
              <tr key={f.id} className={f.gravite === "CRITIQUE" ? "critique" : ""}>
                <td>{api.formatDate(f.creeLe)}</td>
                <td>{f.patient.prenom} {f.patient.nom}</td>
                <td>{f.typeAlerte} ({f.valeur})</td>
                <td>{f.gravite}</td>
                <td>{f.couverture}</td>
                <td>{f.action} {f.referenceAction ? `#${f.referenceAction}` : ""}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="carte">
        <h3>Filtrer les patients</h3>
        <select value={service} onChange={(e) => setService(e.target.value)}>
          <option value="">Tous les services</option>
          <option>Cardiologie</option>
          <option>Pneumologie</option>
          <option>Médecine générale</option>
        </select>{" "}
        <select value={risque} onChange={(e) => setRisque(e.target.value)}>
          <option value="">Tous les risques</option>
          <option>FAIBLE</option>
          <option>MOYEN</option>
          <option>ELEVE</option>
          <option>CRITIQUE</option>
        </select>{" "}
        <button onClick={filtrer}>Filtrer</button>
        <table>
          <thead><tr><th>Id</th><th>Nom</th><th>Service</th><th>Pathologie</th><th>Risque</th><th></th></tr></thead>
          <tbody>
            {patients.map((p) => (
              <tr key={p.id}>
                <td>{p.id}</td>
                <td>{p.prenom} {p.nom}</td>
                <td>{p.serviceHospitalier}</td>
                <td>{p.pathologie}</td>
                <td>{p.niveauRisque}</td>
                <td><button onClick={() => ouvrirDossier(p.id)}>Dossier</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {dossier && (
        <div className="carte">
          <h3>Dossier de {dossier.prenom} {dossier.nom} ({dossier.age} ans) — risque {dossier.niveauRisque}</h3>
          <p><b>Pathologie :</b> {dossier.pathologie}</p>
          <p><b>Dernières constantes :</b> {dossier.constantes.map((c) => `${c.type} ${c.valeur} ${c.unite}`).join(" · ")}</p>
          <p><b>Alertes récentes :</b> {dossier.alertes.length === 0 ? "aucune" : dossier.alertes.map((a) => `${a.type} (${a.gravite})`).join(" · ")}</p>
          <p><b>Traitement :</b> {dossier.traitementEnCours.map((t) => `${t.medicament} : ${t.posologie}`).join(" · ") || "aucun"}</p>
          <p><b>Derniers soins :</b> {dossier.historiqueSoins.map((s) => `${s.date} ${s.acte}`).join(" · ")}</p>
        </div>
      )}
    </section>
  );
}
