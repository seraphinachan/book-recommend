import axios from "axios";

const BASE_URL = 'http://localhost:8080';

export const searchLibrary = async (title) => {
    const response = await axios.get(`${BASE_URL}/api/library`, {
        params: { title },
    });
    return response.data;
};