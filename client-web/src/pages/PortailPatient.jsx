import { useEffect, useState } from "react";
import * as api from "../api";

export default function PortailPatient() {
  const [idPatient, setIdPatient] = useState("PAT-0001");
  const [profil, setProfil] = useState(null);
  const [creneaux, setCreneaux] = useState([]);
  const [rdvs, setRdvs] = useState([]);
  const [ordonnances, setOrdonnances] = useState([]);
  const [message, setMessage] = useState("");

  async function charger() {
    try {
      setProfil(await api.getPatient(idPatient));
      setCreneaux(await api.getCreneaux());
      setRdvs(await api.getMesRdv(idPatient));
      setOrdonnances(await api.getOrdonnances(idPatient));
    } catch (e) {
      setMessage(e.message);
    }
  }

  // recharge tout quand on change de patient
  useEffect(() => {
    charger();
  }, [idPatient]);

  async function reserver(creneauId) {
    try {
      await api.creerRdv({ idPatient, creneauId, motif: "Consultation" });
      setMessage("Rendez-vous réservé ✔");
      charger();
    } catch (e) {
      setMessage(e.message);
    }
  }

  async function annuler(id) {
    try {
      await api.annulerRdv(id);
      setMessage("Rendez-vous annulé ✔");
      charger();
    } catch (e) {
      setMessage(e.message);
    }
  }

  async function enregistrerProfil(e) {
    e.preventDefault();
    try {
      const { telephone, email, adresse } = profil;
      setProfil(await api.majProfil(idPatient, { telephone, email, adresse }));
      setMessage("Profil mis à jour ✔");
    } catch (err) {
      setMessage(err.message);
    }
  }

  return (
    <section>
      <h2>Portail patient</h2>
      <label>
        Je suis le patient :{" "}
        <select value={idPatient} onChange={(e) => setIdPatient(e.target.value)}>
          {api.PATIENTS.map((p) => <option key={p}>{p}</option>)}
        </select>
      </label>
      {message && <p className="message">{message}</p>}

      {profil && (
        <form className="carte" onSubmit={enregistrerProfil}>
          <h3>Mon profil : {profil.prenom} {profil.nom}</h3>
          <label>Téléphone <input value={profil.telephone || ""} onChange={(e) => setProfil({ ...profil, telephone: e.target.value })} /></label>
          <label>E-mail <input value={profil.email || ""} onChange={(e) => setProfil({ ...profil, email: e.target.value })} /></label>
          <label>Adresse <input value={profil.adresse || ""} onChange={(e) => setProfil({ ...profil, adresse: e.target.value })} /></label>
          <button type="submit">Enregistrer</button>
        </form>
      )}

      <div className="carte">
        <h3>Mes rendez-vous</h3>
        <table>
          <thead><tr><th>Date</th><th>Médecin</th><th>Type</th><th>Motif</th><th></th></tr></thead>
          <tbody>
            {rdvs.map((r) => (
              <tr key={r.id}>
                <td>{api.formatDate(r.dateHeure)}</td>
                <td>{r.nomMedecin}</td>
                <td>{r.type}</td>
                <td>{r.motif}</td>
                <td><button onClick={() => annuler(r.id)}>Annuler</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="carte">
        <h3>Créneaux disponibles (10 premiers)</h3>
        <table>
          <thead><tr><th>Date</th><th>Médecin</th><th>Spécialité</th><th></th></tr></thead>
          <tbody>
            {creneaux.slice(0, 10).map((c) => (
              <tr key={c.id}>
                <td>{api.formatDate(c.debut)}</td>
                <td>{c.nomMedecin}</td>
                <td>{c.specialite}</td>
                <td><button onClick={() => reserver(c.id)}>Réserver</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="carte">
        <h3>Mes ordonnances</h3>
        <table>
          <thead><tr><th>Date</th><th>Médecin</th><th>Médicaments</th><th>Posologie</th></tr></thead>
          <tbody>
            {ordonnances.map((o) => (
              <tr key={o.id}><td>{o.date}</td><td>{o.nomMedecin}</td><td>{o.medicaments}</td><td>{o.posologie}</td></tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}
