import { useEffect, useState } from "react";
import { getHealth } from "./api/client";
export default function App() {
  const [status, setStatus] = useState("checking");
  useEffect(() => {
    getHealth().then((data) => setStatus(data.status)).catch(() => setStatus("unavailable"));
  }, []);
  return (
    <main>
      <h1>Library</h1>
      <p>Health: {status}</p>
    </main>
  );
}
