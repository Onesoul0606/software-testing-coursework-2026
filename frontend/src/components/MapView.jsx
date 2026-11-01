import { useState, useEffect } from 'react';
import { MapContainer, TileLayer, Polygon, Popup, useMapEvents, Polyline, Marker } from 'react-leaflet';
import { getAllAreas, createArea, deleteArea } from '../services/api/areasApi';
import AreaFormModal from './AreaFormModal';

const EDINBURGH_CENTRE = [55.9445, -3.1888];

function DrawingLayer({ vertices, onAddVertex }) {
  useMapEvents({
    click(e) {
      onAddVertex({
        lng: e.latlng.lng,
        lat: e.latlng.lat,
      });
    },
  });

  // Convert vertices to leaflet format [lat, lng]
  const positions = vertices.map(v => [v.lat, v.lng]);

  return (
    <>
      {vertices.length > 0 && (
        <Polyline
          positions={positions}
          pathOptions={{
            color: '#3b82f6',
            dashArray: '10, 10',
            weight: 3,
          }}
        />
      )}
      {vertices.map((vertex, index) => (
        <Marker key={index} position={[vertex.lat, vertex.lng]} />
      ))}
    </>
  );
}

export default function MapView() {
  const [areas, setAreas] = useState([]);
  const [isDrawing, setIsDrawing] = useState(false);
  const [vertices, setVertices] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadAreas();
  }, []);

  const loadAreas = async () => {
    try {
      const fetchedAreas = await getAllAreas();
      setAreas(fetchedAreas);
    } catch (error) {
      console.error('Error loading areas:', error);
      alert('Failed to load areas');
    }
  };

  const handleStartDrawing = () => {
    setIsDrawing(true);
    setVertices([]);
  };

  const handleAddVertex = (vertex) => {
    setVertices((prev) => [...prev, vertex]);
  };

  const handleFinishPolygon = () => {
    if (vertices.length < 3) {
      alert('Minimum 3 vertices required');
      return;
    }
    setIsDrawing(false);
    setShowForm(true);
  };

  const handleCancelDrawing = () => {
    setIsDrawing(false);
    setVertices([]);
  };

  const handleUndoLast = () => {
    setVertices((prev) => prev.slice(0, -1));
  };

  const handleCreateArea = async (data) => {
    setLoading(true);
    try {
      await createArea(data);
      await loadAreas();
      setVertices([]);
      setShowForm(false);
      alert('Area created successfully!');
    } catch (error) {
      console.error('Error creating area:', error);
      alert('Failed to create area');
    } finally {
      setLoading(false);
    }
  };

  const handleDeleteArea = async (id) => {
    if (!confirm('Are you sure you want to delete this area?')) {
      return;
    }

    try {
      await deleteArea(id);
      await loadAreas();
      alert('Area deleted successfully!');
    } catch (error) {
      console.error('Error deleting area:', error);
      alert('Failed to delete area');
    }
  };

  const getPolygonColor = (type) => {
    const normalizedType = type.toLowerCase().replace('_', '-');
    return normalizedType === 'no-fly' ? '#dc2626' : '#eab308';
  };

  return (
    <div className="relative w-full h-screen">
      <MapContainer center={EDINBURGH_CENTRE} zoom={15} className="w-full h-full">
        <TileLayer
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
        />

        {areas.map((area) => {
          const positions = area.vertices.map(v => [v.lat, v.lng]);
          const color = getPolygonColor(area.type);

          return (
            <Polygon
              key={area.id}
              positions={positions}
              pathOptions={{
                color: color,
                fillColor: color,
                fillOpacity: 0.3,
                weight: 2,
              }}
            >
              <Popup>
                <div className="p-2 min-w-[280px]">
                  <h3 className="font-bold text-lg">{area.name}</h3>
                  <p className="text-sm text-gray-600">
                    Type: {
                      area.type === 'no-fly' || area.type === 'NO_FLY' 
                        ? 'No-fly Zone' 
                        : 'Restricted'
                    }
                  </p>
                  {(area.type === 'restricted' || area.type === 'RESTRICTED') && (
                    <p className="text-sm text-gray-600">
                      Limits: {area.limits.lower}m - {area.limits.upper === -1 ? '∞' : `${area.limits.upper}m`}
                    </p>
                  )}
                  
                  <div className="mt-3 mb-2">
                    <p className="text-xs font-semibold text-gray-700 mb-1">
                      Vertices ({area.vertices.length} points):
                    </p>
                    <div className="bg-gray-50 p-2 rounded border border-gray-300 max-h-32 overflow-y-auto">
                      {area.vertices.map((vertex, index) => (
                        <div key={index} className="text-xs text-gray-700 font-mono">
                          {index + 1}. Lng: {vertex.lng.toFixed(6)}, Lat: {vertex.lat.toFixed(6)}
                        </div>
                      ))}
                    </div>
                  </div>

                  <button
                    onClick={() => handleDeleteArea(area.id)}
                    className="mt-2 px-3 py-1 bg-red-500 text-white rounded text-sm hover:bg-red-600 w-full"
                  >
                    Delete
                  </button>
                </div>
              </Popup>
            </Polygon>
          );
        })}

        {isDrawing && <DrawingLayer vertices={vertices} onAddVertex={handleAddVertex} />}
      </MapContainer>

      <div className="absolute top-4 right-4 z-[1000] flex flex-col gap-2">
        {!isDrawing ? (
          <button
            onClick={handleStartDrawing}
            className="px-4 py-2 bg-green-600 text-white rounded-lg shadow-lg hover:bg-green-700 font-semibold"
          >
            Add New Area
          </button>
        ) : (
          <div className="bg-white p-4 rounded-lg shadow-lg max-w-xs">
            <p className="text-sm font-semibold text-blue-600 mb-2">Drawing Mode Active</p>
            <p className="text-xs text-gray-600 mb-3">
              Click on map to add vertices. Minimum 3 points required.
            </p>
            <p className="text-sm mb-2">{vertices.length} vertices added</p>
            <div className="flex flex-col gap-2">
              {vertices.length >= 3 && (
                <button
                  onClick={handleFinishPolygon}
                  className="px-4 py-2 bg-green-600 text-white rounded hover:bg-green-700"
                >
                  Finish Polygon
                </button>
              )}
              {vertices.length > 0 && (
                <button
                  onClick={handleUndoLast}
                  className="px-4 py-2 bg-gray-300 rounded hover:bg-gray-400"
                >
                  Undo Last
                </button>
              )}
              <button
                onClick={handleCancelDrawing}
                className="px-4 py-2 bg-red-600 text-white rounded hover:bg-red-700"
              >
                Cancel
              </button>
            </div>
          </div>
        )}

        <div className="bg-white p-4 rounded-lg shadow-lg">
          <div className="flex items-center gap-2 mb-1">
            <div className="w-4 h-4 bg-red-500 opacity-50 border border-red-700"></div>
            <span className="text-xs">No-fly Zone</span>
          </div>
          <div className="flex items-center gap-2">
            <div className="w-4 h-4 bg-yellow-500 opacity-50 border border-yellow-700"></div>
            <span className="text-xs">Restricted Zone</span>
          </div>
        </div>
      </div>

      {showForm && (
        <AreaFormModal
          isOpen={showForm}
          vertices={vertices}
          onClose={() => {
            setShowForm(false);
            setVertices([]);
          }}
          onSubmit={handleCreateArea}
          loading={loading}
        />
      )}
    </div>
  );
}

