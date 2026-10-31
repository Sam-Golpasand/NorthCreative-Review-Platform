import axios from 'axios'
import { useEffect, useState } from 'react';


function App() {

  const [message, setMessage] = useState<string>();

  useEffect(() => { 
    axios.get("/api/").then(response => {
      
      if (response.data) {
        setMessage(response.data);
      } else {
        throw new Error("Couldn't connect to Springboot backend")
      }
    }).catch(e => {
      console.error("There was an error: ", e);
    })
  }, [])

  async function exportEdl() {
    try { 
      console.log("export Started")
      const response = await axios.get<Blob>("/api/edlExport", {
        responseType: "blob"
      });
        
        
          const url = window.URL.createObjectURL(response.data);
          const link = document.createElement('a');

          console.log(response.data);
          link.href = url;
          link.setAttribute("download", "lol.edl");
          document.body.append(link);

          link.click();

          link.parentNode.removeChild(link);
      
    } catch (e) {
      console.error("failed to download edl file", e);
    }
    }
  
  
  return (
    <>
      {message ? < h1 >{message}</h1 > : <h1> no connection 👉👈</h1>}
      {message && <button onClick={exportEdl}>
        exportEdl
      </button>}
    </>
  )
}

export default App
