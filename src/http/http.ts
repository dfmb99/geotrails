
import {LoginForm} from "./httpTypes";
import axios from 'axios';


const server = 'https://geotrails.oa.r.appspot.com/rest/';
export async function loginUser(data: LoginForm) {
    try {
        const result = await axios.put(server + 'user/login', data);
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function docs(type: string) {
    try {
        const result = axios.get('https://geotrails.oa.r.appspot.com/rest/system/docs/' + type)
        return result
    } catch (err) {
        throw err.response;
    }
}