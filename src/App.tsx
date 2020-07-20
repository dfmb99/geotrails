import React, {FC, useEffect} from 'react';
import './App.css';
import {RouteComponentProps, withRouter} from "react-router";
import {dispatchToProps, idiomToProps, StoreProps} from "./store/appStore";
import {Idiom} from "./store/idioms/types";
import Footer from "./components/Footer/Footer";
import Header from "./components/Header/Header";
import {connect} from "react-redux";
import Home from "./components/Home/Home";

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

const App : FC<IProps> = (props) => {

    useEffect(() => {
        let idiom = localStorage.getItem("lang");
        if (idiom !== null) {
            props.setIdiom(changeIdiom(idiom));
        }
    })

    return (
        <React.Fragment>
            <Header/>
            <Home/>
            <Footer/>
        </React.Fragment>
    )
}

export default connect(idiomToProps, dispatchToProps)(withRouter(App));
