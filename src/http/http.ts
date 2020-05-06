import {LoginForm, RegisterForm} from "./httpTypes";
import axios from 'axios';


const server = 'https://geotrails.oa.r.appspot.com/rest/';

function requestHeaders(auth: string | null, idioms: string) {
    return {
        headers: {
            'Content-Type': 'application/json',
            'Authorization': auth,
            'Accept-Language': idioms,
            'User-Agent' : 'web'
        }
    }
}


export async function registerUser(data: RegisterForm , idioms: string) {
    try {
        const result = await axios.post(server + 'user', data, requestHeaders(null, idioms));
        return result
    } catch (err) {
        throw err.response;
    }
}


export async function loginUser(data: LoginForm, idioms: string) {
    try {
        const result = await axios.put(server + 'user', data, requestHeaders(null, idioms));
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
