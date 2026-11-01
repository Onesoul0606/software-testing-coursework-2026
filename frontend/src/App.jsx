import MapView from './components/MapView';
import './index.css';

function App() {
  return (
    <div className="h-screen flex flex-col">
      <header className="bg-white text-black py-4 px-6 shadow-lg">
        <h1 className="text-2xl font-bold">
          Interactive Restricted Area Map Editor
        </h1>
      </header>

      <main className="flex-1 relative">
        <MapView />
      </main>
    </div>
  );
}

export default App;

