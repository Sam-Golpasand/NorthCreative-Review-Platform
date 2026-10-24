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
  
  return (
    <>
      <div className='flex min-h-screen flex-col items-center justify-center gap-4 bg-slate-900 px-6 text-center text-slate-100'>

        {message ? (
          <h1 className='text-3xl font-bold text-emerald-400'>{message}</h1>
        ) : (
          <h1 className='text-3xl font-bold text-rose-400'>no connection 👉👈</h1>
        )}
        <h3 className='text-lg text-slate-400'>Sorry bout that</h3>
      </div>
    </>

  )
}

export default App
