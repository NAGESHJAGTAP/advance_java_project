"use client";

import { useEffect, useState } from "react";
import { useAuth } from "../../context/AuthContext";
import { fetchApi } from "../../lib/api";

type Analytics = {
  totalRequests: number;
  blockedRequests: number;
};

export default function Dashboard() {
  const { user, isLoading } = useAuth();
  const [analytics, setAnalytics] = useState<Analytics | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!isLoading && user) {
      loadAnalytics();
    }
  }, [user, isLoading]);

  const loadAnalytics = async () => {
    try {
      const data = await fetchApi(`/analytics/users/${user?.id}`);
      setAnalytics(data);
    } catch (error) {
      console.error("Failed to load analytics", error);
    } finally {
      setLoading(false);
    }
  };

  if (isLoading || loading) {
    return (
      <div className="flex justify-center items-center py-20">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-500"></div>
      </div>
    );
  }

  if (!user) {
    return (
      <div className="text-center py-20">
        <h2 className="text-2xl text-gray-400">Please login to view dashboard</h2>
      </div>
    );
  }

  return (
    <div className="space-y-8">
      <div className="glass-card p-8 rounded-2xl relative overflow-hidden">
        <div className="absolute top-0 right-0 w-64 h-64 bg-blue-500/10 rounded-full blur-3xl -mr-16 -mt-16"></div>
        <h1 className="text-4xl font-bold mb-2 gradient-text">Dashboard</h1>
        <p className="text-gray-400">Welcome back, {user.name}!</p>
        
        <div className="mt-8 p-6 bg-white/5 border border-white/10 rounded-xl">
          <h3 className="text-sm font-medium text-gray-400 uppercase tracking-wider mb-2">API Key</h3>
          <div className="flex items-center space-x-4">
            <code className="bg-black/40 px-4 py-2 rounded-lg text-green-400 font-mono text-sm border border-green-500/20 flex-1">
              {user.apiKey}
            </code>
            <button
              onClick={() => navigator.clipboard.writeText(user.apiKey)}
              className="px-4 py-2 bg-white/10 hover:bg-white/20 rounded-lg text-sm transition-colors"
            >
              Copy
            </button>
          </div>
          <p className="text-xs text-gray-500 mt-2">Use this key in the X-API-Key header to authenticate your requests.</p>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        <div className="glass-card p-6 rounded-2xl group relative overflow-hidden">
           <div className="absolute inset-0 bg-gradient-to-br from-blue-500/5 to-purple-500/5 opacity-0 group-hover:opacity-100 transition-opacity"></div>
           <h3 className="text-lg font-medium text-gray-300 mb-2">Total Requests</h3>
           <p className="text-5xl font-bold text-white">{analytics?.totalRequests || 0}</p>
        </div>
        
        <div className="glass-card p-6 rounded-2xl group relative overflow-hidden">
           <div className="absolute inset-0 bg-gradient-to-br from-red-500/5 to-orange-500/5 opacity-0 group-hover:opacity-100 transition-opacity"></div>
           <h3 className="text-lg font-medium text-gray-300 mb-2">Blocked Requests</h3>
           <p className="text-5xl font-bold text-red-400">{analytics?.blockedRequests || 0}</p>
        </div>
      </div>
    </div>
  );
}
