import React, {FC, useState} from 'react';
import {RouteComponentProps, withRouter} from "react-router";
import {dispatchToProps, stateToProps, StoreProps} from "../../../store/appStore";
import {connect} from "react-redux";
import './Preferences.css'
import {Switch, Button} from "@material-ui/core";

interface IProps extends RouteComponentProps<any>, StoreProps {
}

const Preferences: FC<IProps> = (props) => {

    const [preferences, setPreferences] = useState<boolean[]>([])

    return (
        <>
            <h2 className='pref-title-wrapper'>{props.idiom.preferences.title}</h2>
            <div className='pref-intro-wrapper'>{props.idiom.preferences.intro}</div>
            <div className='my-profile-preferences-wrapper'>
                <p className='explanaition-wrapper'>{props.idiom.preferences.trail1000}</p>
                <Switch className='switch-wrapper'/>
                <p className='explanaition-wrapper'>{props.idiom.preferences.trail10000}</p>
                <Switch className='switch-wrapper'/>
                <p className='explanaition-wrapper'>{props.idiom.preferences.trail100000}</p>
                <Switch className='switch-wrapper'/>
                <p className='explanaition-wrapper'>{props.idiom.preferences.trail1000000}</p>
                <Switch className='switch-wrapper'/>
                <p className='explanaition-wrapper'>{props.idiom.preferences.quizCompleted}</p>
                <Switch className='switch-wrapper'/>
                <p className='explanaition-wrapper'>{props.idiom.preferences.reportSubmited}</p>
                <Switch className='switch-wrapper'/>
            </div>
            <div className='pref-buttons-wrapper'>
                <Button className='button-wrapper'>{props.idiom.preferences.save}</Button>
                <Button className='button-wrapper'>{props.idiom.preferences.cancel}</Button>
            </div>
        </>
    );
}

export default connect(stateToProps, dispatchToProps)(withRouter(Preferences))
