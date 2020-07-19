import React, {FC, useEffect} from 'react';
import './App.css';
import {Route, RouteComponentProps, Switch, withRouter} from "react-router"
import {dispatchToProps, stateToProps, StoreProps} from "./store/appStore";
import {connect} from "react-redux";
import {Idiom} from "./store/idioms/types";
import jwt_decode from 'jwt-decode';
import Homepage from "./components/Homepage/Homepage";
import Footer from "./components/Footer/Footer";
import Header from "./components/Header/Header"
import AddPath from "./components/AddPath/AddPath";
import NotFound from "./components/NotFound/NotFound";
import Profile from "./components/Profile/Profile";
import ConfirmEmail from "./components/ConfirmEmail/ConfirmEmail";
import GeneralServices from "./services/GeneralServices.json"
import ChangePassword from "./components/ChangePassword/ChangePassword";
import Admin from "./components/Admin/Admin";
import Paths from "./components/Paths/Paths";
import Expired from "./components/Expired/Expired";
import {checkValid, getUser} from "./http/http";
import Game from "./components/Game/Game";
import Reports from "./components/Reports/Reports";
import CreateReport from "./components/Reports/CreateReport/CreateReport";
import GetReport from "./components/Reports/GetReport/GetReport";
import AddQuiz from "./components/Quizzes/AddQuiz/AddQuiz";
import Preferences from "./components/Profile/Preferences/Preferences";
import Quizzes from "./components/Quizzes/Quizzes";
import Quiz from "./components/Quizz/Quizz";
import Quizz from "./components/Quizz/Quizz";
import Leaderboard from "./components/Game/Leaderboard/Leaderboard";

import Groups from "./components/Groups/Groups";
import SingleGroup from "./components/Groups/SingleGroup/SingleGroup";
import Forum from "./components/Groups/Forum/Forum";
import AddGeoPoint from "./components/GeoPoints/AddGeoPoint/AddGeoPoint";
import GeoPoints from "./components/GeoPoints/GeoPoints";
import ClosebyGeoPoints from "./components/GeoPoints/ClosebyGeoPoints/ClosebyGeoPoints";


interface IProps extends RouteComponentProps<any>, StoreProps {

}

export function changeIdiom(lang: string): Idiom {
    switch (lang) {
        case "pt":
            return require("./services/idioms/pt.json")
        case "en":
            return require("./services/idioms/en.json")
        default:
            return require("./services/idioms/en.json")

    }
}

export function validateAuthentication(path: string, logged: boolean, role: number, action1: Function, action2: Function) {
    if(!logged && (path.includes(GeneralServices.paths.confirm) || path.includes(GeneralServices.paths.reset)))
        return
    else if (!logged && path !== GeneralServices.paths.home)
        action1()
    else if (logged && ((path.includes(GeneralServices.paths.admin) && role < 3) || (path.includes(GeneralServices.paths.backoffice) && role < 2)))
        action2()
}


const App: FC<IProps> = (props) => {





    useEffect(() => {
        initCheckSession()
        initIdiom()
    }, [])

    const initCheckSession = () => {
        let token = localStorage.getItem(GeneralServices.localStorage.token);
        let role = localStorage.getItem(GeneralServices.localStorage.role);
        let user = localStorage.getItem(GeneralServices.localStorage.user);
        let profilePic = localStorage.getItem(GeneralServices.localStorage.profilePic);
        if (token !== undefined && user !== undefined && role !== undefined && profilePic !== undefined &&
            token !== null && user !== null && role !== null && profilePic !== null) {
            try {
                checkValid(user).then(
                    response => {
                        const parsedToken: any = jwt_decode(token as string)
                        props.login({
                            token: token as string,
                            user: parsedToken.username,
                            role: parsedToken.role,
                            profilePic: profilePic as string
                        })
                    },
                    error => {
                        props.logout()
                    }
                )
            } catch (e) {
            }
        }
    }

    const initIdiom = () => {
        let idiom = localStorage.getItem(GeneralServices.localStorage.idiom);
        if (idiom !== null) {
            props.setIdiom(changeIdiom(idiom));
        }
    }

    return (
        <React.Fragment>
            <Header/>
            <main>
                <Switch>
                    <Route exact path={GeneralServices.paths.home} render={(props) => <Homepage {...props}/>}/>
                    <Route exact path={GeneralServices.paths.map} render={(props) => <AddPath {...props}/>}/>
                    <Route exact path={GeneralServices.paths.map +'/:id'} render={(props) => <AddPath {...props}/>}/>
                    <Route exact path={GeneralServices.paths.profile} render={(props) => <Profile {...props}/>}/>
                    <Route exact path={GeneralServices.paths.profilePreferences} render={(props) => <Preferences {...props}/>}/>
                    <Route exact path={GeneralServices.paths.confirm + '/:id'} render={(props) => <ConfirmEmail {...props}/>}/>
                    <Route exact path={GeneralServices.paths.reset + '/:token'} render={(props) => <ChangePassword {...props}/>}/>
                    <Route exact path={GeneralServices.paths.admin} render={(props) => <Admin {...props}/>}/>
                    <Route exact path={GeneralServices.paths.paths} render={(props) => <Paths {...props}/>}/>
                    <Route exact path={GeneralServices.paths.game } render={(props) => <Game {...props}/>}/>
                    <Route exact path={GeneralServices.paths.expired + '/:type/:id'} render={(props) => <Expired {...props}/>}/>
                    <Route exact path={GeneralServices.paths.report} render={(props) => <CreateReport {...props}/>}/>
                    <Route exact path={GeneralServices.paths.reports} render={(props) => <Reports {...props}/>}/>
                    <Route exact path={GeneralServices.paths.report + '/:id'} render={(props) => <GetReport {...props}/>}/>
                    <Route exact path={GeneralServices.paths.quizz + '/:id'} render={(props) => <Quizz {...props}/>}/>
                    <Route exact path={GeneralServices.paths.quiz} render={(props) => <AddQuiz {...props}/>}/>
                    <Route exact path={GeneralServices.paths.quizzes} render={(props) => <Quizzes/>}/>
                    <Route exact path={GeneralServices.paths.leaderboard} render={(props) => <Leaderboard {...props}/>}/>
                    <Route exact path={GeneralServices.paths.groups} render={(props) => <Groups {...props}/>}/>
                    <Route exact path={GeneralServices.paths.group +'/:id'} render={(props) => <SingleGroup {...props}/>}/>
                    <Route exact path={GeneralServices.paths.group +'/:id/:title'} render={(props) => <Forum {...props}/>}/>
                    <Route exact path={GeneralServices.paths.geopoint} render={(props) => <AddGeoPoint {...props}/>}/>
                    <Route exact path={GeneralServices.paths.geopoint + '/:id'} render={(props) => <AddGeoPoint {...props}/>}/>
                    <Route exact path={GeneralServices.paths.geopoints} render={(props) => <GeoPoints {...props}/>}/>
                    <Route exact path={GeneralServices.paths.closebyGeopoints} render={(props) => <ClosebyGeoPoints {...props}/>}/>
                    <Route render={(props) => <NotFound {...props}/> }/>
                </Switch>
            </main>
            <Footer/>
        </React.Fragment>
    );
}


export default connect(stateToProps, dispatchToProps)(withRouter(App));

