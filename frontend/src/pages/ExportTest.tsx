import axios from "axios";
import { getErrorMessage, showErrorToast } from "@/utils/toast";


export default function Export() {

  async function exportMarkers() {
    try { 
      console.log("export Started")
      // TODO Replace the request to include project id and verison
      const response = await axios.get<Blob>("/api/exportTest", {
        responseType: "blob"
      });
        
        
          const url = window.URL.createObjectURL(response.data);
          const link = document.createElement('a');

          console.log(response.data);
          link.href = url;
          link.setAttribute("download", "lol.xml");
          document.body.append(link);

          link.click();

          if (link.parentNode) {
            link.parentNode.removeChild(link);
          } 
      
    } catch (e) {
      console.error("failed to download xml file", e);
      showErrorToast(
        "Couldn't export file",
        getErrorMessage(e, "Please try again.")
      )
    }
    }
  
  return (
    <>
      <button  onClick={exportMarkers} style={{ padding: "8px 16px", border: "1px solid #ccc", borderRadius: "4px", backgroundColor: "#f5f5f5", cursor: "pointer" }}>
        exportEdl
      </button>
      </>
    )
}