import {
    AllUsersOrder,
    Message,
    LoginForm,
    MailUpdate,
    PasswordChanger,
    Path,
    RegisterForm,
    User,
    Quiz, Question, Answer, Report, QuizResult, Warning, Group, GeoPoint, Corners
} from "./httpTypes";

import axios from 'axios';
import base64url from "base64url";


const server = 'https://geotrails.oa.r.appspot.com/rest/';

function requestHeaders(auth: string | null, idioms: string) {
    return {
        headers: {
            'Content-Type': 'application/json',
            'Authorization': auth,
            'Accept-Language': idioms
        }
    }
}


export async function registerUser(data: RegisterForm, idioms: string) {
    try {
        const result = await axios.post(server + 'user', data, requestHeaders(null, idioms));
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function registerWidth(data: any, idioms: string) {
    try {
        const result = await axios.post(server + 'user/with', data, requestHeaders(null, idioms));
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


export async function getUser(auth: string, user: string, idioms: string) {
    try {
        const user64 = base64url.encode(user)
        const result = await axios.get(server + 'user/' + user64, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response
    }
}

export async function logoutUser(auth: string, idioms: string) {
    try {
        const result = await axios.delete(server + 'user/', requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response
    }
}


export async function deleteUser(auth: string, user: string, idioms: string) {
    try {
        const user64 = base64url.encode(user)
        const result = await axios.delete(server + 'user/' + user64, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response
    }
}

export async function updateUser(auth: string, data: User, idioms: string) {
    try {
        const result = axios.put(server + 'user/update/', data, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response
    }
}

export async function updateEmail(auth: string, data: MailUpdate, idioms: string) {
    try {

        const result = axios.put(server + 'user/email', data, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response
    }
}

export async function setPassword(auth: string, pwdData: PasswordChanger, idioms: string) {
    try {
        const result = axios.put(server + 'user/password/update/', pwdData, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response
    }
}

export async function setProfilePic(auth: string, user: string, pic: FormData, idioms: string) {
    try {
        const user64 = base64url.encode(user)
        const result = axios.post(server + 'user/pic/' + user64, pic, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response
    }
}

export async function deleteProfilePic(auth: string, user: string, idioms: string) {
    try {
        const user64 = base64url.encode(user)
        const result = axios.delete(server + 'user/pic/' + user64, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response
    }
}

export async function getUsers(auth: string, page: number, elements: number, value: AllUsersOrder, idioms: string) {
    try {
        let path = 'page=' + page;

        if (elements !== 0 && elements !== undefined)
            path = path + '&size=' + elements;

        if (value.by !== '') {
            let value64;
            if (value.value > 0 && value.value < 5)
                value64 = value.value
            else
                value64 = base64url.encode(value.value)

            path = path + '&by=' + value.by + '&value=' + value64;
        }
        if (value.order !== '')
            path = path + '&order=' + value.order;

        const result = axios.get(server + 'user/all?' + path, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response
    }
}


export async function getUsersDir(auth: string, page: number, elements: number, value: AllUsersOrder, orderDir:string, idioms: string) {
    try {
        let path = 'page=' + page + '&orderDir=' + orderDir;

        if (elements !== 0 && elements !== undefined)
            path = path + '&size=' + elements;

        if (value.by !== '') {
            let value64;
            if (value.value > 0 && value.value < 5)
                value64 = value.value
            else
                value64 = base64url.encode(value.value)

            path = path + '&by=' + value.by + '&value=' + value64;
        }
        if (value.order !== '')
            path = path + '&order=' + value.order;

        console.log('user/all?' + path)
        const result = axios.get(server + 'user/all?' + path, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response
    }
}

export async function getLogs(auth: string, page: number, elements: number, value: AllUsersOrder, idioms: string) {
    try {
        let path = 'page=' + page;

        if (elements !== 0 && elements !== undefined)
            path = path + '&size=' + elements;

        if (value.by !== '') {
            let value64;
            if (value.value > 0 && value.value < 5)
                value64 = value.value
            else
                value64 = base64url.encode(value.value)

            path = path + '&by=' + value.by + '&value=' + value64;
        }
        if (value.order !== '')
            path = path + '&order=' + value.order;

        const result = axios.get(server + 'system/logs?' + path, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response
    }
}

export async function resetEmail(name: string) {
    try {
        const base64 = base64url.encode(name)
        const result = axios.put(server + 'user/email/' + name, null, requestHeaders(null, 'pt'))
        return result
    } catch (err) {
        throw err.response
    }
}

export async function resetPassword(user: string) {
    try {
        const result = axios.put(server + 'user/password/reset/' + base64url.encode(user), null, requestHeaders(null, "pt"))
        return result
    } catch (err) {
        throw err.response
    }
}

export async function doResetPassword(token: string, password: string) {
    try {
        const pwd64 = base64url.encode(password)
        const result = axios.put(server + 'user/password/reset/' + token + '/' + pwd64, null, requestHeaders(null, "pt"))
        return result
    } catch (err) {
        throw err.response
    }
}

export async function promoteUser(auth: string, user: string, newRole: number, idioms: string) {
    try {
        const user64 = base64url.encode(user)
        const result = axios.put(server + 'user/promote/' + user64 + '/' + newRole, null, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response
    }
}

export async function doConfirm(name: string) {
    try {
        const result = axios.put(server + 'user/confirm/' + name, null, requestHeaders(null, 'pt'))
        return result
    } catch (err) {
        throw err.response;
    }
}




//pedidos path

export async function postPath(auth: string, path: Path, idioms: string) {
    try {
        const result = axios.post(server + 'path/', path, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function getPath(auth: string, id: number, idioms: string) {
    try {
        const result = axios.get(server + 'path/' + id, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function addPathPic(auth: string, id: number, pic: FormData, idioms: string) {
    try {
        const result = axios.put(server + 'path/pic/' + id, pic, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response
    }
}

export async function getPaths(auth: string, by: string | null, value: string, order: string | null, orderDir: string | null, page: number, size: number, idioms: string) {
    try {
        let query = '?page=' + page + '&size=' + size;
        if (by !== null)
            query = query + '&by=' + by + '&value=' + base64url.encode(value)
        else if (order !== null)
            query += '&order=' + order
        if (orderDir !== null)
            query += '&orderDir=' + orderDir

        const result = axios.get(server + 'path/all' + query, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function updatePath(auth: string, data: Path, idioms: string) {
    try {
        const result = axios.put(server + 'path/', data, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response
    }
}


export async function delPath(auth: string, id: number, idioms: string) {
    try {
        const result = axios.delete(server + 'path/' + id, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}


export async function addFav(auth: string, user: string, id: number, idioms: string) {
    const user64 = base64url.encode(user)
    try {
        const result = axios.put(server + 'user/favourite/' + user64 + '/' + id, id, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response
    }
}

export async function removeFav(auth: string, user: string, id: number, idioms: string) {
    try {
        const user64 = base64url.encode(user)
        const result = axios.delete(server + 'user/favourite/' + user64 + "/" + id, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function getFavs(auth: string, user: string, page: number, size: number, idioms: string) {
    const user64 = base64url.encode(user)
    try {
        let query = '?page=' + page + '&size=' + size;

        const result = axios.get(server + 'user/favourite/' + user64 + query, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function getUsersFav(auth: string, id: number, page: number, size: number, idioms: string) {
    try {
        let query = '?page=' + page + '&size=' + size;

        const result = axios.get(server + 'path/followers/' + id + query, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}


export async function getCloseby(auth: string, page: number, size: number, lat:number, lng: number, distance:number, idiom: string) {
    try {
        let query = '?page=' + page + '&size=' + size;
        const result = axios.get(server + 'path/closeby/' + lat + '/' + lng + '/' + distance + query, requestHeaders(auth, idiom))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function getDailyPath(auth: string, idiom: string) {
    try {
        const result = axios.get(server + 'path/daily', requestHeaders(auth, idiom))
        return result
    } catch (err) {
        throw err.response;
    }
}




//comments

export async function addComment(auth: string, idioms: string, comment: Message) {
    try {
        const result = axios.post(server + 'path/comment/', comment, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function getComments(auth: string, by: string | null, value: string, order: string | null, page: number, size: number, idioms: string) {
    try {
        let query = '?page=' + page + '&size=' + size;
        if (by !== null)
            query = query + '&by=' + by + '&value=' + base64url.encode(value)
        if (order !== null)
            query += '&order=' + order
        const result = axios.get(server + 'path/comment/all' + query, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}




//pedidos quiz/jogo

export async function createQuiz(auth: string, quiz: Quiz, idioms: string) {
    try {
        const result = axios.post(server + 'quizz', quiz, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function getQuiz(auth: string, id: number, idioms: string) {

    try {
        const result = axios.get(server + 'quizz/' + id, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function getQuestion(auth: string, id: number, idioms: string) {

    try {
        const result = axios.get(server + 'question/' + id, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function getQuestionsById(auth: string, idList: number[], idioms: string) {

    try {
        let str = "ids="
        for (let i = 0; i < idList.length; i++) {
            str += idList[i];
            if (idList.length - 1 !== i) {
                str += ","
            }
        }
        const result = axios.get(server + 'question/all/id?' + str, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function postQuestion(auth: string, question: Question, idioms: string) {
    try {

        const result = axios.post(server + 'question', question, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function getQuestions(auth: string, page: number, size: number, idioms: string) {
    try {
        let query = '?page=' + page + '&size=' + size;
        const result = axios.get(server + 'question' + query, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function postResult(auth: string, res: QuizResult, idioms: string) {
    try {
        const result = axios.post(server + 'quizz/result/' , res, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function getPdf(auth: string, id: number, details: boolean|null, idioms: string) {
    try {
        let query = ''
        if(details!== null)
            query = '?detailed=false'
        const result = axios.get(server + 'quizz/pdf/' + id + query, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function getExcel(auth: string, id: number, idioms: string) {
    try {
        const result = axios.get(server + 'quizz/excel/' + id, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function getQuizzes(auth: string, page: number, size: number, by: string|null, value: string|null, order: string|null, orderDir: string|null, idioms: string) {
    try {
        let query = '?page=' + page + '&size=' + size;

        if (by !== null) {
            query = query + '&by=' + by
            if(value !== null)
                query = query + '&value=' + base64url.encode(value)
        }
        else if (order !== null)
            query += '&order=' + order
        if (orderDir !== null)
            query += '&orderDir=' + orderDir

        const result = axios.get(server + 'quizz/all' + query, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}


//pedidos jogo


export async function getGameQuestions(auth: string, total: number, idioms: string) {
    try {
        console.log('game/' + total)
        const result = axios.get(server + 'game/' + total, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}



export async function endGame(auth: string, user:string, total: number, idioms: string) {
    try {
        const user64 = base64url.encode(user)
        const result = axios.put(server + 'game/'+user64+'/'+total,total, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}


//pedidos reports

export async function sendReport(auth: string, report: Report) {
    try {
        const result = axios.post(server + 'report/', report, requestHeaders(auth, 'pt'))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function sendReportPics(auth: string, id: number, pics: FormData) {
    try {
        const result = axios.put(server + 'report/pic/' + id, pics, requestHeaders(auth, 'pt'))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function getReports(auth: string, page: number, size: number, idiom: string, by?: string, value?: string) {
    try {
        let arg = 'report/all?'
        if(by !== undefined && value !== undefined)
            arg += 'by=' + by + '&value=' + value + '&'
        arg += 'page=' + page + '&size=' + size
        const result = axios.get(server + arg, requestHeaders(auth, idiom))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function getReport(auth: string, id: number, idiom: string) {
    try {
        const result = axios.get(server + 'report/' + id, requestHeaders(auth, idiom))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function updateReport(auth: string, report: Report, idiom: string) {
    try {
        const result = axios.put(server + 'report/', report, requestHeaders(auth, idiom))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function postAllQuestions(auth: string, questions: Question[], idioms: string) {
    try {

        const result = axios.post(server + 'question/all/', questions, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;

    }
}




//meteorologia

export async function weather(p: google.maps.LatLng) {
    try {
        const result = axios.get('https://api.openweathermap.org/data/2.5/onecall?lat=' + p.lat.toString() + '&lon=' + p.lng.toString() + '&units=metric&exclude=hourly,minutely&appid=db6598650db1ba9ff1f688fcf7213911')
        return result
    } catch (err) {
        throw err.response;
    }
}




//pedidos do sistema

export async function docs(type: string) {
    try {
        const result = axios.get(server + 'system/docs/' + type)
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function stats(auth: string, idioms: string, kind?: string, from?: number, interval?: number) {
    try {
        let path = server + 'system/metrics'
        if (kind !== undefined)
            path += '/' + kind
        if (from !== undefined)
            path += '?start=' + from
        const result = axios.get(path, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function oldLogs(auth: string) {
    try {
        const result = axios.get(server + "system/oldLogs", requestHeaders(auth, 'pt'))
        return result
    } catch (err) {
        throw err.response;
    }

}

export async function getProperties(auth: string, idiom: string) {
    try {
        const result = axios.get(server + 'system/properties', requestHeaders(auth, idiom))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function changeProperties(auth: string, idiom: string, props: any) {
    try {
        const result = axios.put(server + 'system/properties', props, requestHeaders(auth, idiom))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function getNotifications(auth: string, username: string, idiom: string) {
    try {
        const result = axios.get(server + 'user/notifications/' + base64url.encode(username), requestHeaders(auth, idiom))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function deleteNotification(auth: string, id: number, idiom: string) {
    try {
        const result = axios.delete(server + 'user/notifications/' + id, requestHeaders(auth, idiom))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function getSentiments(auth: string, idiom: string, username: string, page?: number, size?: number) {
    try {
        let url = server + 'system/sentiments'
        if(page !== undefined) {
            url += '?page=' + page
            if(size !== undefined)
                url += '&size=' + size
        } else if(size !== undefined) {
            url += '?size=' + size
        }
        const result = axios.get(url, requestHeaders(auth, idiom))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function handle(auth: string, idiom: string, data: Warning) {
    try {
        const result = axios.put(server + 'system/sentiments/warn', data, requestHeaders(auth, idiom))
        return result
    } catch (err) {
        throw err.response;
    }
}

export async function getReasons(username: string, idiom: string) {
    try {
        const result = axios.get(server + 'system/sentiments/reasons/' + base64url.encode(username), requestHeaders(null, idiom))
        return result
    } catch (err) {
        throw err.response;
    }
}



// pedidos de grupos

export async function createGroup(auth: string, group: Group, idiom: string){
    try{
        const result = axios.post(server+'group/',group, requestHeaders(auth,idiom));
        return result;
    }catch(err){
        throw err.response;
    }
}
export async function getGroups(auth: string, by: string | null, value: string, order: string | null, orderDir: string | null, page: number, size: number,user:string, idioms: string) {
    try {
        let query = '?page=' + page + '&size=' + size;
        if (by !== null)
            query = query + '&by=' + by + '&value=' + base64url.encode(value)
        else if (order !== null)
            query += '&order=' + order
        if (orderDir !== null)
            query += '&orderDir=' + orderDir

        const result = axios.get(server + 'group/all/'+base64url.encode(user), requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}
export async function delGroup(auth: string, id: number, idioms: string) {
    try {
        const result = axios.delete(server + 'group/' + id, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}
export async function getGroup(auth: string, id :number, idioms: string){
    try {
        const result = axios.get(server + 'group/' + id, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}
export async function joinGroup(auth: string, id: number, user: string, idioms: string){
    try{
        const result = axios.put(server+'group/user/'+id+'/'+base64url.encode(user),null ,requestHeaders(auth,idioms));
        return result;
    }catch (err){
        throw err.response;
    }
}
export async function addGroupPath(auth: string, groupID: number, pathID: number, idioms:string){
    try{
        const result = axios.put(server+'group/path/'+groupID+'/'+pathID,null ,requestHeaders(auth,idioms));
        return result;
    }catch (err){
        throw err.response;
    }
}
export async function delGroupPath(auth: string, groupID: number,pathID:number, idioms: string) {
    try {
        const result = axios.delete(server + 'group/path/' + groupID+'/'+pathID, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}
export async function addGroupQuiz(auth: string, groupID: number, quizID: number, idioms:string){
    try{
        const result = axios.put(server+'group/quiz/'+groupID+'/'+quizID,null ,requestHeaders(auth,idioms));
        return result;
    }catch (err){
        throw err.response;
    }
}
export async function delGroupQuiz(auth: string, groupID: number,pathID:number, idioms: string) {
    try {
        const result = axios.delete(server + 'group/quiz/' + groupID+'/'+pathID, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}
export async function addGroupTitle(auth: string, groupID:number, title:string, idioms: string){
    try{
        const result = axios.put(server+'group/title/'+groupID+'/'+base64url.encode(title),null ,requestHeaders(auth,idioms));
        return result;
    }catch(err){
        throw err.response;
    }
}
export async function delGroupTitle(auth: string, groupID:number, title:string, idioms: string){
    try{
        const result = axios.delete(server+'group/path/'+groupID+'/'+title,requestHeaders(auth,idioms));
        return result;
    }catch(err){
        throw err.response;
    }
}
export async function getGroupMessages(auth: string, groupID: number, title:string,order: string | null ,page: number, size: number,idioms: string){
    try {
        let query = '?page=' + page + '&size=' + size;
        if (order !== null)
            query += '&order=' + order;

        const result = axios.get(server + 'group/comment/all/'+groupID+'/'+base64url.encode(title) + query, requestHeaders(auth, idioms))
        return result
    } catch (err) {
        throw err.response;
    }
}
export async function addTitleComment(auth: string, comment:Message, idioms:string){
    try{
        const result = axios.post(server + 'group/comment', comment, requestHeaders(auth, idioms))
        return result
    }catch(err){
        throw err.response;
    }
}






// pedidos de geopoints

export async function addGeopoint(auth: string, geopoint: GeoPoint, idiom: string){
    try{
        const result = axios.post(server + 'geopoint',geopoint, requestHeaders(auth,idiom));
        return result;
    }catch(err){
        throw err.response;
    }
}

export async function addGeopointPic(auth: string,id:number, data: FormData, idiom: string){
    try{
        const result = axios.put(server + 'geopoint/pics/'+id, data, requestHeaders(auth,idiom));
        return result;
    }catch(err){
        throw err.response;
    }
}


export async function deleteGeopoint(auth: string, id: number, idiom: string){
    try{
        const result = axios.delete(server + 'geopoint/' + id, requestHeaders(auth,idiom));
        return result;
    }catch(err){
        throw err.response;
    }
}

export async function getGeopoint(auth: string, id: number, idiom: string){
    try{
        const result = axios.get(server + 'geopoint/' + id, requestHeaders(auth,idiom));
        return result;
    }catch(err){
        throw err.response;
    }
}


export async function getGeopoints(auth: string, page: number, elements: number, value: AllUsersOrder , idiom: string){
    try{
        let path = '?page=' + page + '&size=' + elements;

        if (value.order !== '')
            path = path + '&order=' + value.order;

        if (value.by !== '') {
            let value64;
            if (value.value > 0 && value.value < 5)
                value64 = value.value
            else
                value64 = base64url.encode(value.value)

            path = path + '&by=' + value.by + '&value=' + value64;
        }

        const result = axios.get(server + 'geopoint/all' + path, requestHeaders(auth,idiom));
        return result;
    }catch(err){
        throw err.response;
    }
}

export async function getClosebyGeopoint(auth: string, swLat:number, swLng:number, neLat: number, neLng:number, idiom: string){
    try{
        const result = axios.get(server + 'geopoint/all/closeby/'+swLat+"/"+swLng+"/"+neLat+"/"+neLng, requestHeaders(auth,idiom));
        return result;
    }catch(err){
        throw err.response;
    }
}




export async function checkValid(auth:string, username: string) {
    try {
        const result = axios.get(server + 'user/valid/' + base64url.encode(username),requestHeaders(auth, ""))
        return result
    } catch(err){
        throw err.response;
    }
}

export async function getPreferences(auth:string,username:string){
    try {
        const result = axios.get(server + 'user/preferences/' + base64url.encode(username),requestHeaders(auth, ""))
        return result
    } catch (err) {
        throw err.response;
    }
}
export async function setPrefs(auth:string,username:string, prefs: boolean[]){
    try {
        const result = axios.put(server + 'user/preferences/' + base64url.encode(username),prefs,requestHeaders(auth, ""))
        return result
    } catch (err) {
        throw err.response;
    }
}