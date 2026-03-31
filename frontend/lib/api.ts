export const API_BASE_URL = "http://localhost:8080";

export const fetchApi = async (endpoint: string, options: RequestInit = {}) => {
  const apiKey = typeof window !== "undefined" ? localStorage.getItem("apiKey") || "" : "";
  
  const headers = {
    "Content-Type": "application/json",
    ...options.headers,
  };

  if (apiKey) {
    (headers as any)["X-API-Key"] = apiKey;
  }

  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    ...options,
    headers,
  });

  if (!response.ok) {
    let errorMsg = "API request failed";
    try {
      const errorData = await response.json();
      errorMsg = errorData.message || errorData.error || errorMsg;
    } catch (e) {
      // Ignored
    }
    throw new Error(errorMsg);
  }

  // Handle empty responses
  const text = await response.text();
  return text ? JSON.parse(text) : null;
};
