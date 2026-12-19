import { useEffect, useMemo, useState } from 'react';
import JSZip from 'jszip';
import { Download, FileCode2, FolderGit2, Check, Copy } from 'lucide-react';
import workflowRaw from '/android-project/.github/workflows/build-apk.yml?raw';

const globLoaders = import.meta.glob('/android-project/**/*.{kt,kts,xml,properties,pro,md}', {
  query: '?raw',
  import: 'default',
}) as Record<string, () => Promise<string>>;

export function AndroidProjectHub() {
  const [files, setFiles] = useState<Record<string, string>>({});
  const [loading, setLoading] = useState(true);
  const [selectedPath, setSelectedPath] = useState<string>('.github/workflows/build-apk.yml');
  const [downloading, setDownloading] = useState(false);
  const [copied, setCopied] = useState(false);

  useEffect(() => {
    let active = true;
    async function loadAll() {
      const entries: Record<string, string> = {
        '.github/workflows/build-apk.yml': workflowRaw,
      };
      await Promise.all(
        Object.entries(globLoaders).map(async ([fullPath, loader]) => {
          const clean = fullPath.replace(/^\/android-project\//, '');
          entries[clean] = await loader();
        })
      );
      if (active) {
        setFiles(entries);
        setLoading(false);
      }
    }
    loadAll();
    return () => {
      active = false;
    };
  }, []);

  const sortedPaths = useMemo(() => Object.keys(files).sort(), [files]);

  async function handleDownloadZip() {
    setDownloading(true);
    try {
      const zip = new JSZip();
      Object.entries(files).forEach(([path, content]) => {
        zip.file(path, content);
      });

      const logoRes = await fetch('/ems-logo.png');
      if (logoRes.ok) {
        const logoBlob = await logoRes.blob();
        zip.file('app/src/main/res/drawable/ems_logo.png', logoBlob);
      }

      const blob = await zip.generateAsync({ type: 'blob' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = 'EMS-v7.0-Android.zip';
      a.click();
      URL.revokeObjectURL(url);
    } finally {
      setDownloading(false);
    }
  }

  async function handleCopyFile() {
    const content = files[selectedPath];
    if (!content) return;
    await navigator.clipboard.writeText(content);
    setCopied(true);
    setTimeout(() => setCopied(false), 1800);
  }

  return (
    <div className="space-y-6">
      <div className="rounded-2xl liquid-glass p-6 flex flex-col lg:flex-row lg:items-center lg:justify-between gap-4">
        <div className="space-y-1.5">
          <div className="inline-flex items-center gap-2 px-2.5 py-0.5 rounded-lg bg-blue-600/15 text-blue-700 dark:text-blue-300 text-[11px] font-bold uppercase tracking-wider">
            Version 7.0 · Liquid Glass Release
          </div>
          <h2 className="text-xl font-bold text-slate-900 dark:text-slate-100">
            EMS — Android Studio Project & GitHub Actions APK Builder (V7.0)
          </h2>
          <p className="text-sm text-slate-600 dark:text-slate-400 max-w-3xl">
            Complete Kotlin, Jetpack Compose Liquid Glass v7.0 UI, Room Database (Schema v5 + non-destructive migration), DataStore,
            androidx.biometric Fingerprint Authentication, AIOU &amp; Punjab Curriculum with course codes, Bulk Class Marks Entry,
            Detailed Marks Certificate (DMC) PDFs, Bilingual WhatsApp Alerts, Staff Biodata &amp; Attendance, and GitHub Actions APK workflow.
          </p>
          <div className="flex flex-wrap items-center gap-2 text-xs text-slate-500 dark:text-slate-400 tabular-nums pt-1">
            <span>{sortedPaths.length + 1} project files</span>
            <span aria-hidden="true">·</span>
            <span className="font-semibold text-blue-700 dark:text-blue-300">Version 7.0</span>
            <span aria-hidden="true">·</span>
            <span>Liquid Glass UI</span>
            <span aria-hidden="true">·</span>
            <span>Biometric Auth</span>
            <span aria-hidden="true">·</span>
            <span>Kotlin 2.0.21</span>
            <span aria-hidden="true">·</span>
            <span>AGP 8.6.1</span>
            <span aria-hidden="true">·</span>
            <span>Target SDK 35</span>
          </div>
        </div>
        <button
          onClick={handleDownloadZip}
          disabled={loading || downloading}
          className="inline-flex items-center justify-center gap-2 px-5 py-3 rounded-xl liquid-btn-blue disabled:opacity-60 text-sm font-semibold transition-all whitespace-nowrap shrink-0 cursor-pointer"
        >
          <Download className="w-4 h-4 text-white" />
          {downloading ? 'Packaging ZIP...' : 'Download EMS V7.0 (.zip)'}
        </button>
      </div>

      <div className="rounded-2xl liquid-glass p-5">
        <div className="flex items-center gap-2 text-sm font-semibold text-slate-900 dark:text-slate-100 mb-3">
          <FolderGit2 className="w-4 h-4 text-violet-600 dark:text-violet-400" />
          <span>Build an Installable Android APK in 3 Steps</span>
        </div>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4 text-sm text-slate-600 dark:text-slate-400">
          <div className="p-3.5 rounded-xl bg-white/60 dark:bg-slate-800/60 border border-white/60 dark:border-white/10">
            <div className="font-semibold text-slate-900 dark:text-slate-100 mb-1">1. Extract & Push to GitHub</div>
            <p>Unzip the downloaded archive and push its contents to the <code className="font-mono text-xs">main</code> branch of a GitHub repository.</p>
          </div>
          <div className="p-3.5 rounded-xl bg-white/60 dark:bg-slate-800/60 border border-white/60 dark:border-white/10">
            <div className="font-semibold text-slate-900 dark:text-slate-100 mb-1">2. Automated Gradle Build</div>
            <p>GitHub Actions runs <code className="font-mono text-xs">.github/workflows/build-apk.yml</code> with JDK 17 and Gradle 8.7 automatically.</p>
          </div>
          <div className="p-3.5 rounded-xl bg-white/60 dark:bg-slate-800/60 border border-white/60 dark:border-white/10">
            <div className="font-semibold text-slate-900 dark:text-slate-100 mb-1">3. Download & Install APK</div>
            <p>Download <code className="font-mono text-xs">ems-v7.0-debug-apk</code> from GitHub Actions Artifacts onto any Android device.</p>
          </div>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-4">
        <div className="lg:col-span-4 rounded-2xl liquid-glass overflow-hidden">
          <div className="px-4 py-3 border-b border-slate-200/70 dark:border-white/10 text-xs font-semibold text-slate-600 dark:text-slate-300">
            Source Tree
          </div>
          <div className="max-h-[520px] overflow-y-auto divide-y divide-slate-100/80 dark:divide-slate-800/60">
            {loading ? (
              <div className="p-4 text-sm text-slate-500">Loading Android source files...</div>
            ) : (
              sortedPaths.map((path) => (
                <button
                  key={path}
                  onClick={() => setSelectedPath(path)}
                  className={`w-full text-left px-4 py-2.5 text-xs font-mono flex items-center gap-2 transition-colors cursor-pointer ${
                    selectedPath === path
                      ? 'bg-blue-600/15 text-blue-700 dark:text-blue-300 font-semibold'
                      : 'text-slate-700 dark:text-slate-300 hover:bg-white/60 dark:hover:bg-slate-800/60'
                  }`}
                >
                  <FileCode2 className="w-3.5 h-3.5 shrink-0 opacity-70" />
                  <span className="truncate">{path}</span>
                </button>
              ))
            )}
          </div>
        </div>

        <div className="lg:col-span-8 rounded-2xl liquid-glass overflow-hidden flex flex-col">
          <div className="px-4 py-2.5 border-b border-slate-200/70 dark:border-white/10 flex items-center justify-between gap-2">
            <span className="text-xs font-mono text-slate-700 dark:text-slate-300 truncate">{selectedPath}</span>
            <button
              onClick={handleCopyFile}
              className="h-8 inline-flex items-center justify-center gap-1.5 px-3 rounded-xl liquid-btn-outline text-xs font-semibold transition-colors whitespace-nowrap shrink-0 cursor-pointer"
            >
              {copied ? <Check className="w-3.5 h-3.5 text-emerald-600 dark:text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
              <span>{copied ? 'Copied' : 'Copy'}</span>
            </button>
          </div>
          <pre className="p-4 text-xs font-mono text-slate-800 dark:text-slate-200 overflow-auto max-h-[520px] leading-relaxed">
            <code>{files[selectedPath] ?? ''}</code>
          </pre>
        </div>
      </div>
    </div>
  );
}
