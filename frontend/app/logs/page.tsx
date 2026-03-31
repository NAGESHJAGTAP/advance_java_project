"use client";

import { useEffect, useState } from "react";
import { useAuth } from "../../context/AuthContext";
import { fetchApi } from "../../lib/api";

type RequestLog = {
  id: string;
  userId: string;
  endpoint: string;
  method: string;
  status: number;
  timestamp: string;
};

export default function LogsViewer() {
  const { user, isLoading: authLoading } = useAuth();
  const [logs, setLogs] = useState<RequestLog[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!authLoading && user) {
      loadLogs();
    }
  }, [user, authLoading]);

  const loadLogs = async () => {
    try {
      const data = await fetchApi(`/analytics/users/${user?.id}`);
      // Sort newest first
      const sorted = (data.logs || []).sort((a: any, b: any) => 
        new Date(b.timestamp).getTime() - new Date(a.timestamp).getTime()
      );
      setLogs(sorted);
    } catch (error) {
      console.error("Failed to load request logs", error);
    } finally {
      setLoading(false);
    }
  };

  if (authLoading || loading) {
    return (
      <div className="flex justify-center items-center py-20">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-pink-500"></div>
      </div>
    );
  }

  if (!user) {
    return (
      <div className="text-center py-20">
        <h2 className="text-2xl text-gray-400">Please login to view logs</h2>
      </div>
    );
  }

  return (
    <div className="space-y-8">
      <div className="glass-card p-8 rounded-2xl relative overflow-hidden">
        <div className="absolute top-0 right-0 w-64 h-64 bg-pink-500/10 rounded-full blur-3xl -mr-16 -mt-16"></div>
        
        <div className="flex justify-between items-end mb-8 relative z-10">
          <div>
            <h1 className="text-3xl font-bold mb-2 gradient-text">Request Logs</h1>
            <p className="text-gray-400">Detailed history of recent API requests.</p>
          </div>
          <button 
            onClick={() => { setLoading(true); loadLogs(); }}
            className="flex items-center text-sm bg-white/5 hover:bg-white/10 px-4 py-2 rounded-lg transition-colors border border-white/10"
          >
            Refresh
          </button>
        </div>

        <div className="overflow-x-auto relative z-10">
          <table className="w-full text-left border-collapse">
            <thead>
              <tr className="border-b border-white/10 text-gray-400 text-sm">
                <th className="pb-3 font-medium">Time</th>
                <th className="pb-3 font-medium">Method</th>
                <th className="pb-3 font-medium">Endpoint</th>
                <th className="pb-3 font-medium text-right">Status</th>
              </tr>
            </thead>
            <tbody className="text-sm">
              {logs.length === 0 ? (
                <tr>
                  <td colSpan={4} className="py-8 text-center text-gray-500">
                    No requests logged yet.
                  </td>
                </tr>
              ) : (
                logs.slice(0, 100).map((log) => {
                  const isBlocked = log.status === 429;
                  const isError = log.status >= 500;
                  const isSuccess = log.status >= 200 && log.status < 300;
                  
                  return (
                    <tr key={log.id} className="border-b border-white/5 hover:bg-white/[0.02] transition-colors">
                      <td className="py-3 text-gray-400 font-mono text-xs">
                        {new Date(log.timestamp).toLocaleString()}
                      </td>
                      <td className="py-3">
                        <span className={`px-2 py-1 rounded text-xs font-bold bg-white/10 text-gray-300`}>
                          {log.method}
                        </span>
                      </td>
                      <td className="py-3 font-mono text-blue-300">{log.endpoint}</td>
                      <td className="py-3 text-right font-medium">
                        <span className={
                          isBlocked ? "text-orange-400" :
                          isError ? "text-red-400" :
                          isSuccess ? "text-green-400" : "text-gray-400"
                        }>
                          {log.status}
                        </span>
                      </td>
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>
          {logs.length > 100 && (
            <div className="text-center py-4 text-xs text-gray-500">
              Showing latest 100 logs.
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
