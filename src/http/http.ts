import {LoginForm} from "./httpTypes";
import axios from 'axios';


const server = 'https://geotrails.oa.r.appspot.com/';
export async function loginUser(data: LoginForm) {
    try {
        const result = await axios.put(server + 'users/login', data);
        return result
    } catch (err) {
        throw err.response
    }
}