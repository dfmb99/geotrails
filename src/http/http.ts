import axios from 'axios';

export async function docs(type: string) {
    try {
        const result = axios.get('https://geotrails.oa.r.appspot.com/rest/system/docs/' + type)
        return result
    } catch (err) {
        throw err.response;
    }
}