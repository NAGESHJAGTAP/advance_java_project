"use client";

import { useEffect, useState } from "react";
import { useAuth } from "../../context/AuthContext";
import { fetchApi } from "../../lib/api";

type Rule = {
  id: string;
  userId: string;
  endpoint: string;
  limitCount: number;
  timeWindow: number;
};

export default function RulesManager() {
  const { user, isLoading: authLoading } = useAuth();
  const [rules, setRules] = useState<Rule[]>([]);
  const [loading, setLoading] = useState(true);
  
  const [form, setForm] = useState({ endpoint: "", limitCount: 100, timeWindow: 60 });
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    if (!authLoading && user) {
      loadRules();
    }
  }, [user, authLoading]);

  const loadRules = async () => {
    try {
      const data = await fetchApi("/rate-limit");
      // Filter rules for this user
      setRules(data.filter((r: Rule) => r.userId === user?.id));
    } catch (error) {
      console.error("Failed to load rules", error);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) return;
    setIsSubmitting(true);
    try {
      const newRule = await fetchApi("/rate-limit", {
        method: "POST",
        body: JSON.stringify({
          userId: user.id,
          endpoint: form.endpoint,
          limitCount: form.limitCount,
          timeWindow: form.timeWindow,
        }),
      });
      setRules([...rules, newRule]);
      setForm({ endpoint: "", limitCount: 100, timeWindow: 60 });
    } catch (error) {
      console.error("Failed to create rule", error);
      alert("Failed to create rule.");
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleDelete = async (id: string) => {
    if (!confirm("Are you sure you want to delete this rule?")) return;
    try {
      await fetchApi(`/rate-limit/${id}`, { method: "DELETE" });
      setRules(rules.filter((r) => r.id !== id));
    } catch (error) {
      console.error("Failed to delete rule", error);
      alert("Failed to delete rule.");
    }
  };

  if (authLoading || loading) {
    return (
      <div className="flex justify-center items-center py-20">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-purple-500"></div>
      </div>
    );
  }

  if (!user) {
    return (
      <div className="text-center py-20">
        <h2 className="text-2xl text-gray-400">Please login to manage rules</h2>
      </div>
    );
  }

  return (
    <div className="space-y-8">
      <div className="glass-card p-8 rounded-2xl relative overflow-hidden">
        <div className="absolute top-0 right-0 w-64 h-64 bg-purple-500/10 rounded-full blur-3xl -mr-16 -mt-16"></div>
        <h1 className="text-3xl font-bold mb-2 gradient-text">Rate Limit Rules</h1>
        <p className="text-gray-400 mb-8">Manage API rate limits for specific endpoints.</p>

        <form onSubmit={handleSubmit} className="grid grid-cols-1 md:grid-cols-4 gap-4 items-end bg-white/5 p-6 rounded-xl border border-white/10 mb-8 relative z-10">
          <div className="md:col-span-2">
            <label className="block text-sm font-medium text-gray-300 mb-2">Endpoint (Optional)</label>
            <input
              type="text"
              value={form.endpoint}
              onChange={(e) => setForm({ ...form, endpoint: e.target.value })}
              className="w-full bg-black/40 border border-white/10 rounded-lg px-4 py-2.5 text-white placeholder-gray-500 focus:outline-none focus:border-purple-500 transition-colors"
              placeholder="/api/v1/resource or /**"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-300 mb-2">Limit Count</label>
            <input
              type="number"
              min="1"
              required
              value={form.limitCount}
              onChange={(e) => setForm({ ...form, limitCount: parseInt(e.target.value) || 1 })}
              className="w-full bg-black/40 border border-white/10 rounded-lg px-4 py-2.5 text-white focus:outline-none focus:border-purple-500 transition-colors"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-300 mb-2">Window (seconds)</label>
            <input
              type="number"
              min="1"
              required
              value={form.timeWindow}
              onChange={(e) => setForm({ ...form, timeWindow: parseInt(e.target.value) || 1 })}
              className="w-full bg-black/40 border border-white/10 rounded-lg px-4 py-2.5 text-white focus:outline-none focus:border-purple-500 transition-colors"
            />
          </div>
          <div className="md:col-span-4 mt-2">
            <button
              type="submit"
              disabled={isSubmitting}
              className="w-full md:w-auto bg-purple-600 hover:bg-purple-700 text-white font-medium py-2.5 px-6 rounded-lg transition-colors disabled:opacity-50"
            >
              {isSubmitting ? "Adding..." : "Add Rule"}
            </button>
          </div>
        </form>

        <div className="overflow-x-auto relative z-10">
          <table className="w-full text-left border-collapse">
            <thead>
              <tr className="border-b border-white/10 text-gray-400 text-sm">
                <th className="pb-3 font-medium">Endpoint</th>
                <th className="pb-3 font-medium">Limit</th>
                <th className="pb-3 font-medium">Window</th>
                <th className="pb-3 font-medium text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="text-sm">
              {rules.length === 0 ? (
                <tr>
                  <td colSpan={4} className="py-8 text-center text-gray-500 flex-1">
                    No custom rules found. Default rule (60 req / 60s) applies.
                  </td>
                </tr>
              ) : (
                rules.map((rule) => (
                  <tr key={rule.id} className="border-b border-white/5 hover:bg-white/[0.02] transition-colors">
                    <td className="py-4 font-mono text-blue-300">{rule.endpoint || "/**"}</td>
                    <td className="py-4 text-white">{rule.limitCount} req</td>
                    <td className="py-4 text-gray-400">{rule.timeWindow}s</td>
                    <td className="py-4 text-right">
                      <button
                        onClick={() => handleDelete(rule.id)}
                        className="text-red-400 hover:text-red-300 py-1 px-3 rounded bg-red-400/10 hover:bg-red-400/20 transition-colors"
                      >
                        Delete
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
