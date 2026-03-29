const API = "http://localhost:8080/api";

async function safeJson(res) {
  const text = await res.text();
  try {
    return text ? JSON.parse(text) : null;
  } catch {
    return text;
  }
}

export async function getProjects() {
  const res = await fetch(`${API}/projects`);
  if (!res.ok) throw new Error(await res.text());
  return res.json();
}

export async function createProject(name) {
  const res = await fetch(`${API}/projects`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ name }),
  });

  if (!res.ok) throw new Error(await res.text());
  return res.json();
}

export async function uploadAnalysisZip(projectId, file) {
  const form = new FormData();
  form.append("file", file);

  const res = await fetch(`${API}/projects/${projectId}/analyses/upload`, {
    method: "POST",
    body: form,
  });

  if (!res.ok) throw new Error(await res.text());
  return res.json();
}

export async function parseMock(analysisId) {
  const res = await fetch(`${API}/analyses/${analysisId}/parse-mock`, {
    method: "POST",
  });

  if (!res.ok) throw new Error(await res.text());
  return safeJson(res);
}

export async function parseZip(analysisId) {
  const res = await fetch(`${API}/analyses/${analysisId}/parse`, {
    method: "POST",
  });

  if (!res.ok) throw new Error(await res.text());
  return safeJson(res);
}

export async function upsertSettings(analysisId, settings) {
  const res = await fetch(`${API}/analyses/${analysisId}/settings`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(settings),
  });

  if (!res.ok) throw new Error(await res.text());
  return res.json();
}

export async function runTbdyChecks(analysisId) {
  const res = await fetch(`${API}/analyses/${analysisId}/checks/run`, {
    method: "POST",
  });

  if (!res.ok) throw new Error(await res.text());
  return safeJson(res);
}

export async function getFindings(analysisId) {
  const res = await fetch(`${API}/analyses/${analysisId}/findings`);
  if (!res.ok) throw new Error(await res.text());
  return res.json();
}

export async function getBaseShear(analysisId) {
  const res = await fetch(`${API}/analyses/${analysisId}/base-shear`);
  if (!res.ok) throw new Error(await res.text());
  return res.json();
}