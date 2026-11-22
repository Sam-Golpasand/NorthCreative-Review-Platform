export default function Home() {  
  return ( 
    <main className="min-h-screen bg-gray-50 p-10">
      <h1 className="text-3xl font-bold text-gray-900">
        North Creative Academy
      </h1>
  
      <p className="mt-4 text-gray-600">
        Workspace coming soon.
      </p>
  
      <a
        href="/auth/login"
        className="mt-6 inline-block text-purple-600 hover:underline"
      >
        Go to login
      </a>
    </main>
  )
}