import Link from "next/link";

export default function Home() {
  return (
    <div className="flex flex-col items-center justify-center min-h-[80vh] text-center px-4 relative">
      <div className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[80px] md:w-[800px] h-[800px] bg-gradient-to-tr from-blue-500/20 via-purple-500/20 to-pink-500/20 rounded-full blur-[100px] -z-10 pointer-events-none"></div>
      
      <div className="inline-flex items-center space-x-2 bg-white/5 border border-white/10 rounded-full px-4 py-1.5 mb-8 backdrop-blur-md">
        <span className="flex h-2 w-2 rounded-full bg-green-500 animate-pulse"></span>
        <span className="text-sm font-medium text-gray-300">System Online and Secure</span>
      </div>
      
      <h1 className="text-5xl md:text-7xl font-extrabold tracking-tight mb-6 mt-10">
        Intelligent <span className="gradient-text">API Protection</span>
      </h1>
      
      <p className="text-xl md:text-2xl text-gray-400 mb-12 max-w-3xl leading-relaxed">
        Enterprise-grade rate limiting and analytics. Control traffic, monitor usage, and secure your endpoints with high precision.
      </p>
      
      <div className="flex flex-col sm:flex-row items-center gap-4">
        <Link 
          href="/register" 
          className="px-8 py-4 bg-white text-black font-semibold rounded-xl hover:bg-gray-100 transition-colors shadow-[0_0_30px_rgba(255,255,255,0.3)] hover:shadow-[0_0_40px_rgba(255,255,255,0.4)]"
        >
          Get Started Now
        </Link>
        <Link 
          href="/login" 
          className="px-8 py-4 bg-white/5 border border-white/10 text-white font-semibold rounded-xl hover:bg-white/10 transition-colors"
        >
          Sign In
        </Link>
      </div>

      <div className="mt-24 grid grid-cols-1 md:grid-cols-3 gap-8 w-full max-w-5xl">
        <div className="glass-card p-6 rounded-2xl text-left border-t border-blue-500/30">
          <div className="w-12 h-12 bg-blue-500/20 rounded-xl flex items-center justify-center mb-4 border border-blue-500/30">
            <svg className="w-6 h-6 text-blue-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 6V4m0 2a2 2 0 100 4m0-4a2 2 0 110 4m-6 8a2 2 0 100-4m0 4a2 2 0 110-4m0 4v2m0-6V4m6 6v10m6-2a2 2 0 100-4m0 4a2 2 0 110-4m0 4v2m0-6V4" />
            </svg>
          </div>
          <h3 className="text-xl font-bold mb-2 text-gray-200">Dynamic Rules</h3>
          <p className="text-gray-400 text-sm">Configure granular rate limits per endpoint with our powerful management dashboard.</p>
        </div>

        <div className="glass-card p-6 rounded-2xl text-left border-t border-purple-500/30">
          <div className="w-12 h-12 bg-purple-500/20 rounded-xl flex items-center justify-center mb-4 border border-purple-500/30">
            <svg className="w-6 h-6 text-purple-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" />
            </svg>
          </div>
          <h3 className="text-xl font-bold mb-2 text-gray-200">Live Analytics</h3>
          <p className="text-gray-400 text-sm">Monitor traffic and blocked requests in real-time with comprehensive usage statistics.</p>
        </div>

        <div className="glass-card p-6 rounded-2xl text-left border-t border-pink-500/30">
          <div className="w-12 h-12 bg-pink-500/20 rounded-xl flex items-center justify-center mb-4 border border-pink-500/30">
            <svg className="w-6 h-6 text-pink-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
            </svg>
          </div>
          <h3 className="text-xl font-bold mb-2 text-gray-200">Secure by Default</h3>
          <p className="text-gray-400 text-sm">Generate secure API keys instantly and manage access through a unified interface.</p>
        </div>
      </div>
    </div>
  );
}
