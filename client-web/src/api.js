// Adresse de la Gateway : variable d'environnement au build Docker, sinon localhost:8080
const GATEWAY = import.meta.env.VITE_GATEWAY_URL || "http://localhost:8080";

export const PATIENTS = ["PAT-0001", "PAT-0002", "PAT-0003", "PAT-0004", "PAT-0005"];

/** Fonction de base : envoie une requête et renvoie le JSON (ou lance une erreur lisible). */
async function http(chemin, options = {}) {
  const rep = await fetch(GATEWAY + chemin, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });
  if (!rep.ok) {
    let detail = "";
    try {
      const corps = await rep.json();
      detail = corps.erreur || corps.message || "";
    } catch {
      /* pas de JSON dans la réponse */
    }
    throw new Error(`Erreur ${rep.status} : ${detail || chemin}`);
  }
  return rep.status === 204 ? null : rep.json();
}

// ---------- REST : portail patient ----------
export const getPatient = (id) => http(`/api/patients/${id}`);
export const majProfil = (id, profil) =>
  http(`/api/patients/${id}`, { method: "PUT", body: JSON.stringify(profil) });
export const getCreneaux = () => http("/api/creneaux");
export const getMesRdv = (id) => http(`/api/patients/${id}/rendez-vous`);
export const creerRdv = (rdv) =>
  http("/api/rendez-vous", { method: "POST", body: JSON.stringify(rdv) });
export const annulerRdv = (id) => http(`/api/rendez-vous/${id}`, { method: "DELETE" });
export const getOrdonnances = (id) => http(`/api/patients/${id}/ordonnances`);

// ---------- GraphQL : toujours un POST avec { query, variables } ----------
export async function graphql(query, variables = {}) {
  const r = await http("/graphql", {
    method: "POST",
    body: JSON.stringify({ query, variables }),
  });
  if (r.errors) throw new Error(r.errors[0].message);
  return r.data;
}

// ---------- Façade de l'orchestrateur (A) → SOAP ----------
export const verifierDroits = (idPatient, codeActe) =>
  http(`/orchestrateur/assurance/droits?idPatient=${idPatient}&codeActe=${codeActe}`);
export const emettreFeuille = (demande) =>
  http("/orchestrateur/assurance/feuilles-de-soins", { method: "POST", body: JSON.stringify(demande) });
export const getHistorique = (idPatient) => http(`/orchestrateur/assurance/historique/${idPatient}`);
export const getWorkflows = () => http("/orchestrateur/workflows");

/** Petit outil : "2026-12-02T10:00:00" -> "2026-12-02 10:00" */
export const formatDate = (d) => (d ? String(d).replace("T", " ").slice(0, 16) : "");
