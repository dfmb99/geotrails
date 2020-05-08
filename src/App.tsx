import React, {FC, useEffect} from 'react';
import './App.css';
import GeneralServices from "./services/GeneralServices.json"
import {Route, RouteComponentProps, Switch, withRouter} from "react-router"
import {dispatchToProps, stateToProps, StoreProps} from "./store/appStore";
import {connect} from "react-redux";
import {Idiom} from "./store/idioms/types";
import jwt_decode from 'jwt-decode';
import Endpoints from "./components/Docs/Endpoints/Endpoints";
import Types from "./components/Docs/Types/Types";
import Homepage from "./components/Homepage/Homepage";
import Footer from "./components/Footer/Footer";
import Header from "./components/Header/Header"
import MapPage from "./components/MapPage/MapPage";
import NotFound from "./components/NotFound/NotFound";
import Profile from "./components/Profile/Profile";
import ConfirmEmail from "./components/ConfirmEmail/ConfirmEmail";
import ForgotPassword from "./components/ForgotPassword/ForgotPassword";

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

const App: FC<IProps> = (props) => {

    useEffect(() => {
        initCheckSession()
        initIdiom()
    })

    const initCheckSession = () => {
        let token = localStorage.getItem(GeneralServices.localStorage.token);
        let role = localStorage.getItem(GeneralServices.localStorage.role);
        let user = localStorage.getItem(GeneralServices.localStorage.user);
        if (token !== undefined && user !== undefined && role !== undefined &&
            token !== null && user !== null && role !== null) {
            try {
                const parsedToken: any = jwt_decode(token)
                props.login({
                    token: token,
                    user: parsedToken.username,
                    role: parsedToken.role
                })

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
            <Header />
            <main>
                <Switch>
                    <Route exact path={'/'} render={(props) => <Homepage {...props}/>}/>
                    <Route exact path={'/endpoints'} render={(props) => <Endpoints {...props}/>}/>
                    <Route exact path={'/types'} render={(props) => <Types {...props}/>}/>
                    <Route exact path={'/map'} render={(props) => <MapPage {...props}/>}/>
                    <Route exact path={'/profile'} render={(props) => <Profile {...props}/>}/>
                    <Route exact path={'/confirm/:id'} render={(props) => <ConfirmEmail {...props}/>} />
                    <Route exact path={'/forgot'} render={(props) => <ForgotPassword {...props}/>} />
                    <Route component={NotFound} />
                </Switch>
            </main>
            <Footer />
        </React.Fragment>
    );
}

export default connect(stateToProps, dispatchToProps)(withRouter(App));
