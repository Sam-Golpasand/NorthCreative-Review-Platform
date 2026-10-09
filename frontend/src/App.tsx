import axios from 'axios'
import { useEffect, useState } from 'react';


function App() {

  const [message, setMessage] = useState<string>();

  useEffect(() => { 
    axios.get("http://localhost:8080/api/").then(response => {
      
      if (response.data) {
        setMessage(response.data);
      } else {
        throw new Error("Couldn't connect to Springboot backend")
      }
    }).catch(e => {
      console.error("There was an error: ", e);
    })
  }, [])
  
  return (
    <>
      {message ? < h1 >{message}</h1 > : <h1> no connection 👉👈</h1>}
    </>
  )
}

export default App
