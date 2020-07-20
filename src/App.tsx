import React, {FC, useEffect} from 'react';
import './App.css';
import {Route, RouteComponentProps, Switch, withRouter} from "react-router";
import {dispatchToProps, idiomToProps, StoreProps} from "./store/appStore";
import {Idiom} from "./store/idioms/types";
import Footer from "./components/Footer/Footer";
import Header from "./components/Header/Header";
import {connect} from "react-redux";
import Home from "./components/Home/Home";
import NotFound from "./components/NotFound/NotFound";

interface IProps extends RouteComponentProps<any>, StoreProps {

}

export function changeIdiom(lang: string): Idiom {
    switch (lang) {
        case "pt":
            return require("./services/pt.json")
        case "en":
            return require("./services/en.json")
        default:
            return require("./services/pt.json")
    }
}

const App: FC<IProps> = (props) => {

    useEffect(() => {
        let idiom = localStorage.getItem("lang");
        if (idiom !== null) {
            props.setIdiom(changeIdiom(idiom));
        }
        console.log(process.env.PUBLIC_URL)
        console.log(props.match.url)
    })

    return (
        <React.Fragment>
            <Header/>
            <main>
                <Switch>
                    <Route exact path={process.env.PUBLIC_URL + '/'} render={(props) => <Home/>}/>
                    <Route render={(props) => <NotFound/>}/>
                </Switch>
            </main>
            <Footer/>
        </React.Fragment>
    )
}

export default connect(idiomToProps, dispatchToProps)(withRouter(App))
