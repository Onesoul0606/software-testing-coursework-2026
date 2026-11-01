const API_BASE_URL = (import.meta.env?.VITE_API_BASE_URL || '/api').replace(/\/$/, '');

export const getAllAreas = async () => {
  const res = await fetch(`${API_BASE_URL}/areas`);
  const data = await res.json();
  
  if (!data.success || !data.data) {
    throw new Error(data.error || 'Failed to fetch areas');
  }
  
  return data.data.areas;
};

export const getAreaById = async (id) => {
  const res = await fetch(`${API_BASE_URL}/areas/${id}`);
  const data = await res.json();
  
  if (!data.success || !data.data) {
    throw new Error(data.error || 'Area not found');
  }
  
  return data.data;
};

export const createArea = async (areaData) => {
  const res = await fetch(`${API_BASE_URL}/areas`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(areaData),
  });
  
  const data = await res.json();
  
  if (!data.success || !data.data) {
    throw new Error(data.error || 'Failed to create area');
  }
  
  return data.data;
};

export const updateArea = async (id, areaData) => {
  const res = await fetch(`${API_BASE_URL}/areas/${id}`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(areaData),
  });
  
  const data = await res.json();
  
  if (!data.success || !data.data) {
    throw new Error(data.error || 'Failed to update area');
  }
  
  return data.data;
};

export const deleteArea = async (id) => {
  const res = await fetch(`${API_BASE_URL}/areas/${id}`, {
    method: 'DELETE',
  });
  
  const data = await res.json();
  
  if (!data.success) {
    throw new Error(data.error || 'Failed to delete area');
  }
};

