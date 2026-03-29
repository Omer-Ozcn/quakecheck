import { useEffect, useMemo, useState } from "react";
import {
  createProject,
  getFindings,
  getProjects,
  parseMock,
  parseZip,
  runTbdyChecks,
  upsertSettings,
  uploadAnalysisZip,
  getBaseShear,
} from "./api";

function Badge({ value }) {
  const cls =
    value === "HIGH"
      ? "bg-red-100 text-red-700 ring-red-200"
      : value === "MEDIUM"
      ? "bg-orange-100 text-orange-700 ring-orange-200"
      : "bg-emerald-100 text-emerald-700 ring-emerald-200";

  return (
    <span
      className={`inline-flex items-center px-2.5 py-1 text-xs font-bold rounded-full ring-1 ${cls}`}
    >
      {value}
    </span>
  );
}

function Card({ title, subtitle, children, right }) {
  return (
    <div className="bg-white border border-slate-200 rounded-2xl shadow-sm">
      <div className="px-5 py-4 border-b border-slate-100 flex items-start justify-between gap-4">
        <div>
          <h2 className="text-base font-extrabold text-slate-900">{title}</h2>
          {subtitle ? <p className="mt-1 text-sm text-slate-500">{subtitle}</p> : null}
        </div>
        {right ? <div>{right}</div> : null}
      </div>
      <div className="p-5">{children}</div>
    </div>
  );
}

export default function App() {
  const [projects, setProjects] = useState([]);
  const [selectedProjectId, setSelectedProjectId] = useState(null);

  const [newName, setNewName] = useState("");

  const [file, setFile] = useState(null);
  const [uploading, setUploading] = useState(false);

  const [analysis, setAnalysis] = useState(null); // {id, projectId, status, originalFilename}
  const [findings, setFindings] = useState([]);
  const [loadingFindings, setLoadingFindings] = useState(false);
  const [baseShearRows, setBaseShearRows] = useState([]);

  const [severityFilter, setSeverityFilter] = useState("ALL");

  const [settings, setSettings] = useState({
    hazardLevel: "DD2",
    soilClass: "ZC",
    importanceFactor: 1.0,
    systemType: "RC_FRAME",
    rFactor: 8.0,
    driftLimit: 0.02,
    equivalentBaseShearX: 2996,
    equivalentBaseShearY: 2830,
  });

  const selectedProject = useMemo(
    () => projects.find((p) => p.id === selectedProjectId) ?? null,
    [projects, selectedProjectId]
  );

  const filteredFindings = useMemo(() => {
    if (severityFilter === "ALL") return findings;
    return findings.filter((f) => f.severity === severityFilter);
  }, [findings, severityFilter]);

  async function loadProjects() {
    const data = await getProjects();
    setProjects(data);
    if (!selectedProjectId && data?.length) setSelectedProjectId(data[0].id);
  }

  useEffect(() => {
    loadProjects();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  async function onCreateProject(e) {
    e.preventDefault();
    const name = newName.trim();
    if (!name) return;

    const created = await createProject(name);
    setNewName("");
    await loadProjects();
    setSelectedProjectId(created.id);
    setAnalysis(null);
    setFindings([]);
    setFile(null);
    setBaseShearRows([]);
  }

  async function onUpload() {
    if (!selectedProjectId) return alert("Project seç.");
    if (!file) return alert("Zip dosyası seç.");

    try {
      setUploading(true);
      const created = await uploadAnalysisZip(selectedProjectId, file);
      setAnalysis(created);
      setFindings([]);
      setBaseShearRows([]);
    } catch (e) {
      console.error(e);
      alert("Upload failed. Backend loglarına bak.");
    } finally {
      setUploading(false);
    }
  }

  async function onParseMock() {
    if (!analysis?.id) return;

    try {
      setLoadingFindings(true);
      await parseMock(analysis.id);
      const data = await getFindings(analysis.id);
      setFindings(data);
    } catch (e) {
      console.error(e);
      alert("Parse/findings failed. Backend loglarına bak.");
    } finally {
      setLoadingFindings(false);
    }
  }

  async function onParseZipReal() {
    if (!analysis?.id) return;

    try {
      setLoadingFindings(true);
      await parseZip(analysis.id);
      const rows = await getBaseShear(analysis.id);
      setBaseShearRows(rows);
      alert("ZIP parsed ✅");
    } catch (e) {
      console.error(e);
      alert("Parse ZIP failed. Backend loglarına bak.");
    } finally {
      setLoadingFindings(false);
    }
  }

  async function onRunTbdyChecks() {
    if (!analysis?.id) return;

    try {
      setLoadingFindings(true);

      await upsertSettings(analysis.id, {
        ...settings,
        importanceFactor: Number(settings.importanceFactor),
        rFactor: Number(settings.rFactor),
        driftLimit: Number(settings.driftLimit),
        equivalentBaseShearX:
          settings.equivalentBaseShearX !== "" && settings.equivalentBaseShearX != null
            ? Number(settings.equivalentBaseShearX)
            : null,
        equivalentBaseShearY:
          settings.equivalentBaseShearY !== "" && settings.equivalentBaseShearY != null
            ? Number(settings.equivalentBaseShearY)
            : null,
      });

      await runTbdyChecks(analysis.id);

      const data = await getFindings(analysis.id);
      setFindings(data);

      const rows = await getBaseShear(analysis.id);
      setBaseShearRows(rows);
    } catch (e) {
      console.error(e);
      alert("TBDY checks failed. Backend loglarına bak.");
    } finally {
      setLoadingFindings(false);
    }
  }

  return (
    <div className="min-h-screen bg-slate-50">
      <div className="max-w-6xl mx-auto px-4 py-6">
        <div className="grid grid-cols-1 md:grid-cols-12 gap-6">
          {/* Sidebar */}
          <aside className="md:col-span-4">
            <div className="bg-white border border-slate-200 rounded-2xl shadow-sm p-5">
              <div className="flex items-start justify-between">
                <div>
                  <h1 className="text-3xl font-black text-slate-900">QuakeCheck</h1>
                  <p className="mt-2 text-sm text-slate-500">
                    SAP2000 / ETABS output validator (MVP)
                  </p>
                </div>
                <span className="text-xs font-bold px-2 py-1 rounded-full bg-slate-900 text-white">
                  v0.1
                </span>
              </div>

              <form onSubmit={onCreateProject} className="mt-5">
                <label className="text-xs font-bold text-slate-700">Create project</label>
                <div className="mt-2 flex gap-2">
                  <input
                    value={newName}
                    onChange={(e) => setNewName(e.target.value)}
                    placeholder="e.g. 10F RC Building"
                    className="w-full px-3 py-2 rounded-xl border border-slate-200 focus:outline-none focus:ring-2 focus:ring-slate-900"
                  />
                  <button
                    type="submit"
                    className="px-4 py-2 rounded-xl bg-slate-900 text-white font-bold hover:bg-slate-800"
                  >
                    Create
                  </button>
                </div>
              </form>

              <div className="mt-6">
                <div className="flex items-center justify-between">
                  <p className="text-xs font-bold text-slate-700">Projects</p>
                  <button
                    onClick={loadProjects}
                    className="text-xs font-bold text-slate-600 hover:text-slate-900"
                  >
                    Refresh
                  </button>
                </div>

                <div className="mt-3 space-y-2">
                  {projects.map((p) => {
                    const active = p.id === selectedProjectId;
                    return (
                      <button
                        key={p.id}
                        onClick={() => {
                          setSelectedProjectId(p.id);
                          setAnalysis(null);
                          setFindings([]);
                          setFile(null);
                          setBaseShearRows([]);
                        }}
                        className={[
                          "w-full text-left p-3 rounded-2xl border transition",
                          active
                            ? "bg-slate-900 text-white border-slate-900"
                            : "bg-white text-slate-900 border-slate-200 hover:border-slate-400",
                        ].join(" ")}
                      >
                        <div className="text-sm font-extrabold">{p.name}</div>
                        <div
                          className={`mt-1 text-[11px] ${
                            active ? "text-white/70" : "text-slate-500"
                          }`}
                        >
                          {p.id}
                        </div>
                      </button>
                    );
                  })}
                </div>

                {!projects.length ? (
                  <p className="mt-3 text-sm text-slate-500">Henüz proje yok.</p>
                ) : null}
              </div>
            </div>
          </aside>

          {/* Main */}
          <main className="md:col-span-8 space-y-6">
            <Card
              title="Project workspace"
              subtitle={
                selectedProject
                  ? `Selected: ${selectedProject.name}`
                  : "Select a project from the left"
              }
              right={
                <div className="text-xs font-bold text-slate-500">
                  API: <span className="text-slate-900">localhost:8080</span>
                </div>
              }
            >
              <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
                <div className="border border-slate-200 rounded-2xl p-4">
                  <p className="text-xs font-bold text-slate-700">Upload SAP output (zip)</p>
                  <p className="mt-1 text-sm text-slate-500">
                    Demo için herhangi bir zip olur (test.zip).
                  </p>

                  <div className="mt-3 flex items-center gap-3">
                    <input
                      type="file"
                      accept=".zip"
                      onChange={(e) => setFile(e.target.files?.[0] ?? null)}
                      className="block w-full text-sm text-slate-600
                                 file:mr-3 file:py-2 file:px-3
                                 file:rounded-xl file:border-0
                                 file:bg-slate-100 file:text-slate-900
                                 file:font-bold hover:file:bg-slate-200"
                    />
                  </div>

                  <div className="mt-4 flex flex-wrap gap-2">
                    <button
                      onClick={onUpload}
                      disabled={uploading}
                      className="px-4 py-2 rounded-xl bg-slate-900 text-white font-bold hover:bg-slate-800 disabled:opacity-50"
                    >
                      {uploading ? "Uploading..." : "Upload"}
                    </button>

                    <button
                      onClick={onParseMock}
                      disabled={!analysis?.id || loadingFindings}
                      className="px-4 py-2 rounded-xl bg-white border border-slate-200 text-slate-900 font-bold hover:border-slate-400 disabled:opacity-50"
                    >
                      {loadingFindings ? "Parsing..." : "Parse mock"}
                    </button>

                    <button
                      onClick={onParseZipReal}
                      disabled={!analysis?.id || loadingFindings}
                      className="px-4 py-2 rounded-xl bg-white border border-slate-200 text-slate-900 font-bold hover:border-slate-400 disabled:opacity-50"
                    >
                      {loadingFindings ? "Parsing..." : "Parse ZIP (real)"}
                    </button>

                    <button
                      onClick={onRunTbdyChecks}
                      disabled={!analysis?.id || loadingFindings}
                      className="px-4 py-2 rounded-xl bg-emerald-600 text-white font-bold hover:bg-emerald-700 disabled:opacity-50"
                    >
                      {loadingFindings ? "Running..." : "Run TBDY checks"}
                    </button>
                  </div>

                  {/* Settings mini form */}
                  <div className="mt-4 grid grid-cols-2 gap-2">
                    <select
                      value={settings.hazardLevel}
                      onChange={(e) =>
                        setSettings((s) => ({ ...s, hazardLevel: e.target.value }))
                      }
                      className="text-sm px-3 py-2 rounded-xl border border-slate-200 bg-white"
                    >
                      <option value="DD1">DD1</option>
                      <option value="DD2">DD2</option>
                      <option value="DD3">DD3</option>
                      <option value="DD4">DD4</option>
                    </select>

                    <select
                      value={settings.soilClass}
                      onChange={(e) =>
                        setSettings((s) => ({ ...s, soilClass: e.target.value }))
                      }
                      className="text-sm px-3 py-2 rounded-xl border border-slate-200 bg-white"
                    >
                      <option value="ZA">ZA</option>
                      <option value="ZB">ZB</option>
                      <option value="ZC">ZC</option>
                      <option value="ZD">ZD</option>
                      <option value="ZE">ZE</option>
                    </select>

                    <input
                      type="number"
                      step="0.1"
                      value={settings.importanceFactor}
                      onChange={(e) =>
                        setSettings((s) => ({
                          ...s,
                          importanceFactor: Number(e.target.value),
                        }))
                      }
                      className="text-sm px-3 py-2 rounded-xl border border-slate-200"
                      placeholder="Importance factor"
                    />

                    <input
                      type="number"
                      step="0.01"
                      value={settings.driftLimit}
                      onChange={(e) =>
                        setSettings((s) => ({
                          ...s,
                          driftLimit: Number(e.target.value),
                        }))
                      }
                      className="text-sm px-3 py-2 rounded-xl border border-slate-200"
                      placeholder="Drift limit"
                    />

                    <input
                      type="text"
                      value={settings.systemType}
                      onChange={(e) =>
                        setSettings((s) => ({ ...s, systemType: e.target.value }))
                      }
                      className="text-sm px-3 py-2 rounded-xl border border-slate-200 col-span-2"
                      placeholder="System type (e.g. RC_FRAME)"
                    />

                    <input
                      type="number"
                      step="0.1"
                      value={settings.rFactor}
                      onChange={(e) =>
                        setSettings((s) => ({ ...s, rFactor: Number(e.target.value) }))
                      }
                      className="text-sm px-3 py-2 rounded-xl border border-slate-200 col-span-2"
                      placeholder="R factor"
                    />

                    <input
                      type="number"
                      step="0.01"
                      value={settings.equivalentBaseShearX}
                      onChange={(e) =>
                        setSettings((s) => ({
                          ...s,
                          equivalentBaseShearX:
                            e.target.value === "" ? "" : Number(e.target.value),
                        }))
                      }
                      className="text-sm px-3 py-2 rounded-xl border border-slate-200"
                      placeholder="Equivalent Base Shear X"
                    />

                    <input
                      type="number"
                      step="0.01"
                      value={settings.equivalentBaseShearY}
                      onChange={(e) =>
                        setSettings((s) => ({
                          ...s,
                          equivalentBaseShearY:
                            e.target.value === "" ? "" : Number(e.target.value),
                        }))
                      }
                      className="text-sm px-3 py-2 rounded-xl border border-slate-200"
                      placeholder="Equivalent Base Shear Y"
                    />
                  </div>

                  {analysis ? (
                    <div className="mt-4 rounded-2xl bg-slate-50 border border-slate-200 p-3">
                      <div className="flex items-center justify-between gap-3">
                        <div>
                          <p className="text-xs font-bold text-slate-700">Last analysis</p>
                          <p className="text-sm font-extrabold text-slate-900">
                            {analysis.originalFilename}
                          </p>
                          <p className="mt-1 text-[12px] text-slate-500">
                            ID: {analysis.id}
                          </p>
                        </div>
                        <span className="text-xs font-bold px-3 py-1 rounded-full bg-slate-900 text-white">
                          {analysis.status}
                        </span>
                      </div>
                    </div>
                  ) : (
                    <div className="mt-4 text-sm text-slate-500">
                      Henüz upload yapılmadı.
                    </div>
                  )}
                </div>

                <div className="border border-slate-200 rounded-2xl p-4">
                  <p className="text-xs font-bold text-slate-700">How it works</p>
                  <ul className="mt-2 text-sm text-slate-600 space-y-2 list-disc pl-5">
                    <li>Project seç</li>
                    <li>ZIP upload et</li>
                    <li>Parse ZIP (real) → DB’ye drift/mode/base shear yazılır</li>
                    <li>Run TBDY checks → findings oluşur</li>
                  </ul>

                  <div className="mt-4 rounded-2xl bg-emerald-50 border border-emerald-200 p-3">
                    <p className="text-sm font-extrabold text-emerald-800">CV Impact</p>
                    <p className="mt-1 text-sm text-emerald-700">
                      React + Tailwind + Spring Boot + PostgreSQL + File upload + Flyway +
                      Domain logic
                    </p>
                  </div>
                </div>
              </div>
            </Card>

            <Card
              title="Base Shear Results"
              subtitle={
                analysis?.id
                  ? "Parsed base shear rows from ZIP"
                  : "Upload and parse ZIP to see base shear values"
              }
            >
              {!baseShearRows.length ? (
                <div className="text-sm text-slate-500">
                  Henüz base shear verisi yok.
                </div>
              ) : (
                <div className="overflow-x-auto">
                  <table className="w-full text-left">
                    <thead>
                      <tr className="text-xs text-slate-500">
                        <th className="py-2">Load Case</th>
                        <th className="py-2">Base Shear (kN)</th>
                        <th className="py-2">Scale Factor</th>
                      </tr>
                    </thead>
                    <tbody>
                      {baseShearRows.map((row, i) => (
                        <tr
                          key={`${row.loadCase}-${i}`}
                          className="border-t border-slate-100"
                        >
                          <td className="py-3 font-mono text-sm text-slate-800">
                            {row.loadCase}
                          </td>
                          <td className="py-3 text-sm text-slate-700">
                            {row.baseShearKn}
                          </td>
                          <td className="py-3 text-sm text-slate-700">
                            {row.scaleFactor}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </Card>

            <Card
              title="Findings"
              subtitle={
                analysis?.id
                  ? `Analysis: ${analysis.id}`
                  : "Upload a zip and run Parse mock / Parse ZIP to generate findings"
              }
              right={
                <div className="flex items-center gap-2">
                  <label className="text-xs font-bold text-slate-600">Severity</label>
                  <select
                    value={severityFilter}
                    onChange={(e) => setSeverityFilter(e.target.value)}
                    className="text-sm px-3 py-2 rounded-xl border border-slate-200 bg-white"
                  >
                    <option value="ALL">ALL</option>
                    <option value="HIGH">HIGH</option>
                    <option value="MEDIUM">MEDIUM</option>
                    <option value="LOW">LOW</option>
                  </select>
                </div>
              }
            >
              {!filteredFindings.length ? (
                <div className="text-sm text-slate-500">
                  Henüz finding yok. Upload + Parse + Checks yap.
                </div>
              ) : (
                <div className="overflow-x-auto">
                  <table className="w-full text-left">
                    <thead>
                      <tr className="text-xs text-slate-500">
                        <th className="py-2">Severity</th>
                        <th className="py-2">Status</th>
                        <th className="py-2">Code</th>
                        <th className="py-2">TBDY Ref</th>
                        <th className="py-2">Formula</th>
                        <th className="py-2">Title</th>
                        <th className="py-2">Recommendation</th>
                      </tr>
                    </thead>
                    <tbody>
                      {filteredFindings.map((f) => (
                        <tr key={f.id} className="border-t border-slate-100 align-top">
                          <td className="py-3">
                            <Badge value={f.severity} />
                          </td>

                          <td className="py-3 text-sm font-bold text-slate-700">
                            {f.status}
                          </td>

                          <td className="py-3 font-mono text-xs text-slate-700">
                            {f.code}
                          </td>

                          <td className="py-3 text-sm text-slate-700">
                            {f.tbdyReference || "-"}
                          </td>

                          <td className="py-3 text-xs font-mono text-slate-600">
                            {f.formulaText || "-"}
                          </td>

                          <td className="py-3 font-bold text-slate-900">
                            {f.title}
                            {f.evidence ? (
                              <div className="mt-1 text-xs text-slate-500">
                                Evidence:{" "}
                                <span className="font-mono break-all">
                                  {JSON.stringify(f.evidence)}
                                </span>
                              </div>
                            ) : null}
                          </td>

                          <td className="py-3 text-sm text-slate-700">
                            {f.recommendation}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </Card>
          </main>
        </div>
      </div>
    </div>
  );
}