"use client";

import Link from "next/link";
import { useAuth } from "../context/AuthContext";

export default function Navbar() {
  const { user, logout } = useAuth();

  return (
    <nav className="glass sticky top-0 z-50 w-full mb-8">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between h-16">
          <div className="flex items-center space-x-4">
            <Link href="/" className="text-xl font-bold gradient-text">
              Nexus Limit
            </Link>
          </div>
          <div className="flex items-center space-x-6">
            <Link href="/dashboard" className="text-sm font-medium hover:text-blue-400 transition-colors">
              Dashboard
            </Link>
            <Link href="/rules" className="text-sm font-medium hover:text-purple-400 transition-colors">
              Rate Limits
            </Link>
            <Link href="/logs" className="text-sm font-medium hover:text-pink-400 transition-colors">
              Request Logs
            </Link>
            {user ? (
              <div className="flex items-center space-x-4 ml-4 pl-4 border-l border-white/10">
                <span className="text-sm text-gray-400">{user.name}</span>
                <button
                  onClick={logout}
                  className="text-sm text-red-400 hover:text-red-300 transition-colors"
                >
                  Logout
                </button>
              </div>
            ) : (
              <div className="flex items-center space-x-4 ml-4 pl-4 border-l border-white/10">
                <Link href="/login" className="text-sm font-medium hover:text-blue-400 transition-colors">
                  Login
                </Link>
              </div>
            )}
          </div>
        </div>
      </div>
    </nav>
  );
}
