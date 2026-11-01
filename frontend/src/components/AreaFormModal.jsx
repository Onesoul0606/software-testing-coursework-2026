import { useState } from 'react';

export default function AreaFormModal({ isOpen, vertices, onClose, onSubmit, loading = false }) {
  const [name, setName] = useState('');
  const [type, setType] = useState('no-fly');
  const [lowerLimit, setLowerLimit] = useState('');
  const [upperLimit, setUpperLimit] = useState('');

  if (!isOpen) return null;

  const handleTypeChange = (newType) => {
    setType(newType);

    setLowerLimit('');
    setUpperLimit('');
  };

  const handleLowerLimitChange = (e) => {
    setLowerLimit(e.target.value);
  };

  const handleUpperLimitChange = (e) => {
    setUpperLimit(e.target.value);
  };

  const validateAltitudeLimits = () => {
    if (type === 'restricted') {
      if (lowerLimit === '' || lowerLimit.trim() === '') {
        return 'Lower limit is required';
      }
      if (upperLimit === '' || upperLimit.trim() === '') {
        return 'Upper limit is required';
      }
      
      const lower = parseInt(lowerLimit, 10);
      const upper = parseInt(upperLimit, 10);
      
      if (isNaN(lower) || lower < 0) {
        return 'Lower limit must be a valid non-negative number';
      }
      if (isNaN(upper) || upper < 0) {
        return 'Upper limit must be a valid non-negative number';
      }
      if (upper <= lower) {
        return 'Upper limit must be greater than lower limit';
      }
    }
    return null;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    const error = validateAltitudeLimits();
    if (error) {
      alert(error);
      return;
    }

    if (!name.trim()) {
      alert('Name is required');
      return;
    }

    await onSubmit({
      name,
      type,
      limits: {
        lower: type === 'no-fly' ? 0 : parseInt(lowerLimit, 10),
        upper: type === 'no-fly' ? -1 : parseInt(upperLimit, 10),
      },
      vertices,
    });
  };

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-[2000]">
      <div className="bg-white rounded-lg p-6 max-w-2xl w-full max-h-[90vh] overflow-y-auto mx-4">
        <h2 className="text-2xl font-bold mb-4">Create Restricted Area</h2>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-sm font-medium mb-1">Name *</label>
            <input
              type="text"
              value={name}
              onChange={(e) => setName(e.target.value)}
              className="w-full px-4 py-2 border rounded-lg focus:ring-2 focus:ring-blue-500"
              placeholder="Enter area name"
              required
            />
          </div>

          <div>
            <label className="block text-sm font-medium mb-2">Type *</label>
            <div className="grid grid-cols-2 gap-4">
              <label
                className={`flex items-center p-3 border-2 rounded-lg cursor-pointer transition ${
                  type === 'no-fly'
                    ? 'border-red-500 bg-red-50'
                    : 'border-gray-300 hover:border-gray-400'
                }`}
              >
                <input
                  type="radio"
                  value="no-fly"
                  checked={type === 'no-fly'}
                  onChange={(e) => handleTypeChange(e.target.value)}
                  className="mr-3"
                />
                <div>
                  <span className="font-semibold text-red-700">No-fly Zone</span>
                  <p className="text-xs text-gray-600">Complete prohibition at all altitudes</p>
                </div>
              </label>

              <label
                className={`flex items-center p-3 border-2 rounded-lg cursor-pointer transition ${
                  type === 'restricted'
                    ? 'border-yellow-500 bg-yellow-50'
                    : 'border-gray-300 hover:border-gray-400'
                }`}
              >
                <input
                  type="radio"
                  value="restricted"
                  checked={type === 'restricted'}
                  onChange={(e) => handleTypeChange(e.target.value)}
                  className="mr-3"
                />
                <div>
                  <span className="font-semibold text-yellow-700">Restricted Zone</span>
                  <p className="text-xs text-gray-600">
                    Altitude range restriction (can fly above/below)
                  </p>
                </div>
              </label>
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium mb-1">Lower Limit (m) *</label>
              {type === 'no-fly' ? (
                <input
                  type="number"
                  value={0}
                  disabled
                  className="w-full px-4 py-2 border rounded-lg bg-gray-100 text-gray-600 cursor-not-allowed"
                />
              ) : (
                <input
                  type="number"
                  value={lowerLimit}
                  onChange={handleLowerLimitChange}
                  min="0"
                  max="999"
                  className="w-full px-4 py-2 border rounded-lg border-yellow-500 focus:ring-2 focus:ring-yellow-500"
                />
              )}
              <p className="text-xs text-gray-500 mt-1">
                {type === 'no-fly' ? 'Fixed at ground level' : 'Restriction starts from this altitude'}
              </p>
            </div>

            <div>
              <label className="block text-sm font-medium mb-1">Upper Limit (m) *</label>
              {type === 'no-fly' ? (
                <div className="w-full px-4 py-2 border-2 rounded-lg bg-red-50 border-red-300 text-red-700 font-semibold flex items-center cursor-not-allowed">
                  <span>∞ (All altitudes)</span>
                </div>
              ) : (
                <input
                  type="number"
                  value={upperLimit}
                  onChange={handleUpperLimitChange}
                  min={lowerLimit === '' ? undefined : parseInt(lowerLimit, 10) + 1}
                  max="1000"
                  className="w-full px-4 py-2 border rounded-lg border-yellow-500 focus:ring-2 focus:ring-yellow-500"
                />
              )}
              <p className="text-xs text-gray-500 mt-1">
                {type === 'no-fly' ? 'No altitude allowed' : 'Restriction ends at this altitude'}
              </p>
            </div>
          </div>

          {type === 'restricted' && lowerLimit !== '' && upperLimit !== '' && (
            <div className="p-3 bg-yellow-50 border border-yellow-300 rounded-lg">
              <p className="text-sm text-yellow-800">
                <span className="font-semibold">Flight Rules:</span>
                <br />
                <span className="text-red-600">Forbidden:</span> {lowerLimit}m - {upperLimit}m
                <br />
                <span className="text-green-600">Allowed:</span> Below {lowerLimit}m or Above{' '}
                {upperLimit}m
              </p>
            </div>
          )}

          <div>
            <label className="block text-sm font-medium mb-1">
              Vertices ({vertices.length} points)
            </label>
            <div className="bg-gray-50 p-3 rounded border max-h-40 overflow-y-auto">
              {vertices.map((v, index) => (
                <div key={index} className="text-sm text-gray-700 font-mono">
                  {index + 1}. Lng: {v.lng.toFixed(6)}, Lat: {v.lat.toFixed(6)}
                </div>
              ))}
            </div>
            <p className="text-xs text-gray-500 mt-1">
              Coordinates automatically captured from map
            </p>
          </div>

          <div className="flex justify-end gap-2 pt-4 border-t">
            <button
              type="button"
              onClick={onClose}
              disabled={loading}
              className="px-6 py-2 border rounded-lg hover:bg-gray-100 transition disabled:opacity-50"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={loading}
              className="px-6 py-2 text-white rounded-lg transition disabled:opacity-50 bg-green-600 hover:bg-green-700"
            >
              {loading ? 'Creating...' : `Create ${type === 'no-fly' ? 'No-fly' : 'Restricted'} Zone`}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

