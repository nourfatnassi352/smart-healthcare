import { useEffect, useState } from "react";
import * as api from "../api";

const LETTRES = ["C", "CS", "V", "K", "B", "Z"];

export default function EspaceAssurance() {
  const [idPatient, setIdPatient] = useState("PAT-0001");
  const [codeActe, setCodeActe] = useState("C");
  const [droits, setDroits] = useState(null);
  const [acte, setActe] = useState({ lettreCle: "C", coefficient: 1, libelle: "Consultation" });
  const [historique, setHistorique] = useState([]);
  const [workflows, setWorkflows] = useState([]);
  const [message, setMessage] = useState("");

  async function verifier() {
    try {
      setDroits(await api.verifierDroits(idPatient, codeActe));
      setMessage("");
    } catch (e) {
      setDroits(null);
      setMessage(e.message);
    }
  }

  async function emettre() {
    try {
      const f = await api.emettreFeuille({
        idPatient,
        idMedecin: "MED-03",
        actes: [{ ...acte, coefficient: Number(acte.coefficient) }],
      });
      setMessage(`Feuille ${f.numero} émise : total ${f.montantTotal} DT, part CNAM ${f.partCnam} DT ✔`);
      chargerHistorique();
    } catch (e) {
      setMessage(e.message);
    }
  }

  async function chargerHistorique() {
    try {
      setHistorique(await api.getHistorique(idPatient));
    } catch (e) {
      setHistorique([]);
      setMessage(e.message);
    }
  }

  useEffect(() => {
    chargerHistorique();
  }, [idPatient]);

  // journal des workflows, rechargé toutes les 3 s
  useEffect(() => {
    const charger = () => api.getWorkflows().then(setWorkflows).catch(() => {});
    charger();
    const minuteur = setInterval(charger, 3000);
    return () => clearInterval(minuteur);
  }, []);

  return (
    <section>
      <h2>Espace assurance (CNAM)</h2>
      <label>
        Patient :{" "}
        <select value={idPatient} onChange={(e) => setIdPatient(e.target.value)}>
          {[...api.PATIENTS, "PAT-9999"].map((p) => <option key={p}>{p}</option>)}
        </select>
      </label>
      {message && <p className="message">{message}</p>}

      <div className="carte">
        <h3>Vérifier les droits</h3>
        Acte :{" "}
        <select value={codeActe} onChange={(e) => setCodeActe(e.target.value)}>
          {LETTRES.map((l) => <option key={l}>{l}</option>)}
        </select>{" "}
        <button onClick={verifier}>Vérifier</button>
        {droits && (
          <p className={droits.couvert ? "ok" : "ko"}>
            {droits.couvert ? "✔ Couvert" : "✘ Non couvert"} — matricule {droits.matriculeCnam} — taux {droits.taux} % — fin des droits {droits.finDroits}
            <br />
            {droits.message}
          </p>
        )}
      </div>

      <div className="carte">
        <h3>Émettre une feuille de soins</h3>
        <select value={acte.lettreCle} onChange={(e) => setActe({ ...acte, lettreCle: e.target.value })}>
          {LETTRES.map((l) => <option key={l}>{l}</option>)}
        </select>{" "}
        Coefficient <input type="number" value={acte.coefficient} onChange={(e) => setActe({ ...acte, coefficient: e.target.value })} />{" "}
        Libellé <input value={acte.libelle} onChange={(e) => setActe({ ...acte, libelle: e.target.value })} />{" "}
        <button onClick={emettre}>Émettre</button>
      </div>

      <div className="carte">
        <h3>Historique certifié</h3>
        <table>
          <thead><tr><th>Numéro</th><th>Date</th><th>Actes</th><th>Total</th><th>Taux</th><th>Part CNAM</th><th>Part patient</th></tr></thead>
          <tbody>
            {historique.map((f) => (
              <tr key={f.numero}>
                <td>{f.numero}</td>
                <td>{f.dateEmission}</td>
                <td>{f.actes.map((a) => `${a.lettreCle} ${a.coefficient}`).join(", ")}</td>
                <td>{f.montantTotal} DT</td>
                <td>{f.taux} %</td>
                <td>{f.partCnam} DT</td>
                <td>{f.partPatient} DT</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="carte">
        <h3>Journal des workflows d'urgence</h3>
        {workflows.length === 0 && <p>Aucun workflow exécuté pour l'instant.</p>}
        {workflows.map((w, i) => (
          <div key={i} className="workflow">
            <b>{w.idPatient}</b> — {w.typeAlerte} ({w.gravite}) — début {api.formatDate(w.debut)}
            <ul>
              {w.etapes.map((e, j) => (
                <li key={j} className={e.statut === "OK" ? "ok" : "ko"}>
                  {e.heure} · {e.nom} → {e.statut} {e.detail ? `(${e.detail})` : ""}
                </li>
              ))}
            </ul>
          </div>
        ))}
      </div>
    </section>
  );
}
