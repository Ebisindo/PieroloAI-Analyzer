import { Activity, ArrowDownToLine, ArrowUpFromLine, BarChart3, ShieldCheck, Target, Waves } from "lucide-react";

const timeframes = [
  { key: "D1", title: "Daily narrative", detail: "Higher-timeframe directional bias", required: true },
  { key: "H4", title: "4-hour structure", detail: "Dealing range, POIs and retracement", required: true },
  { key: "M15", title: "15-minute execution", detail: "MSS, displacement and entry confirmation", required: true },
];

function Metric({ label, value, note }: { label: string; value: string; note: string }) {
  return <div className="rounded-xl border border-[var(--border)] bg-[var(--surface)] p-4"><p className="text-xs text-[var(--muted)]">{label}</p><p className="mt-2 text-xl font-semibold">{value}</p><p className="mt-1 text-xs text-[var(--muted)]">{note}</p></div>;
}

export default function Home() {
  return <main className="mx-auto min-h-screen max-w-7xl px-5 py-8 md:px-8">
    <header className="flex flex-wrap items-center justify-between gap-4 border-b border-[var(--border)] pb-6">
      <div><div className="flex items-center gap-2 text-sm font-semibold tracking-[0.18em] text-[var(--accent)]"><Activity size={17}/> PIEROLOAI</div><h1 className="mt-2 text-2xl font-semibold tracking-tight md:text-3xl">Institutional Chart Analyzer</h1><p className="mt-1 text-sm text-[var(--muted)]">Multi-timeframe SMC / ICT analysis workspace</p></div>
      <div className="rounded-full border border-[var(--border)] px-3 py-2 text-xs text-[var(--muted)]">FOUNDATION PREVIEW · NOT CONNECTED TO LIVE MARKETS</div>
    </header>

    <section className="mt-8 grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
      <Metric label="Analysis status" value="Awaiting charts" note="Upload all three timeframes" />
      <Metric label="Directional bias" value="Undetermined" note="Daily context required" />
      <Metric label="Premium / Discount" value="Uncalculated" note="Requires validated swing points" />
      <Metric label="Execution decision" value="NO SIGNAL" note="No chart evidence submitted" />
    </section>

    <section className="mt-8 grid gap-6 lg:grid-cols-[1.5fr_1fr]">
      <div className="rounded-2xl border border-[var(--border)] bg-[var(--surface)] p-5 md:p-6">
        <div className="flex items-start justify-between gap-3"><div><h2 className="text-lg font-semibold">Start a multi-timeframe analysis</h2><p className="mt-1 text-sm text-[var(--muted)]">Submit screenshots from the same instrument and compatible market session.</p></div><BarChart3 className="text-[var(--accent)]"/></div>
        <div className="mt-6 space-y-4">{timeframes.map((item) => <div key={item.key} className="rounded-xl border border-dashed border-[var(--border)] bg-[var(--background)] p-4"><div className="flex flex-wrap items-center justify-between gap-2"><div><div className="flex items-center gap-2"><span className="rounded-md bg-[var(--surface-raised)] px-2 py-1 text-xs font-bold text-[var(--accent)]">{item.key}</span><h3 className="text-sm font-semibold">{item.title}</h3></div><p className="mt-2 text-xs text-[var(--muted)]">{item.detail}</p></div><span className="text-xs text-[var(--muted)]">Required</span></div><label className="mt-4 flex cursor-not-allowed items-center justify-center gap-2 rounded-lg border border-[var(--border)] px-3 py-3 text-sm text-[var(--muted)]" aria-disabled="true"><ArrowUpFromLine size={16}/> Upload control will be enabled in the chart-ingestion milestone</label></div>)}</div>
        <p className="mt-4 text-xs leading-5 text-[var(--muted)]">This first foundation release is a UI scaffold. Image ingestion, AI interpretation and executable analysis are not yet connected.</p>
      </div>

      <aside className="space-y-4">
        <div className="rounded-2xl border border-[var(--border)] bg-[var(--surface)] p-5"><div className="flex items-center gap-2"><Target className="text-[var(--accent)]" size={18}/><h2 className="font-semibold">Analysis guardrails</h2></div><ul className="mt-4 space-y-3 text-sm text-[var(--muted)]"><li className="flex gap-2"><ShieldCheck size={16} className="mt-0.5 shrink-0 text-[var(--positive)]}/> No fabricated levels or unobserved liquidity events.</li><li className="flex gap-2"><ShieldCheck size={16} className="mt-0.5 shrink-0 text-[var(--positive)]}/> Deterministic range and risk calculations.</li><li className="flex gap-2"><ShieldCheck size={16} className="mt-0.5 shrink-0 text-[var(--positive)]}/> Higher-timeframe context before lower-timeframe execution.</li><li className="flex gap-2"><ShieldCheck size={16} className="mt-0.5 shrink-0 text-[var(--positive)]}/> WAIT / NO TRADE are first-class outcomes.</li></ul></div>
        <div className="rounded-2xl border border-[var(--border)] bg-[var(--surface)] p-5"><div className="flex items-center gap-2"><Waves className="text-[var(--accent)]" size={18}/><h2 className="font-semibold">Decision framework</h2></div><div className="mt-4 space-y-3 text-sm"><div className="flex items-center justify-between"><span className="text-[var(--muted)]">Bullish candidate</span><span className="flex items-center gap-1 text-[var(--positive)]"><ArrowUpFromLine size={14}/> Discount + HL</span></div><div className="flex items-center justify-between"><span className="text-[var(--muted)]">Bearish candidate</span><span className="flex items-center gap-1 text-[var(--negative)]"><ArrowDownToLine size={14}/> Premium + LH</span></div><div className="border-t border-[var(--border)] pt-3 text-xs leading-5 text-[var(--muted)]">Neither location alone is an entry signal. Structural confirmation and risk validation are mandatory.</div></div></div>
      </aside>
    </section>
    <footer className="mt-8 border-t border-[var(--border)] py-5 text-xs leading-5 text-[var(--muted)]">PieroloAI Analyzer is an analytical tool, not financial advice or an automated trading system. All outputs require independent verification.</footer>
  </main>;
}
