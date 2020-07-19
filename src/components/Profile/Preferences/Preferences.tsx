import React, {FC, useEffect, useState} from 'react';
import {RouteComponentProps, withRouter} from "react-router";
import {dispatchToProps, stateToProps, StoreProps} from "../../../store/appStore";
import {connect} from "react-redux";
import './Preferences.css'
import {Switch, Button} from "@material-ui/core";
import {getPreferences, setPrefs} from "../../../http/http";
import GeneralServices from "../../../services/GeneralServices.json"

interface IProps extends RouteComponentProps<any>, StoreProps {
}

const Preferences: FC<IProps> = (props) => {

    const [preferences, setPreferences] = useState<boolean[]>([])
    const [active,setActive]=useState<boolean>(false);


    useEffect(()=>{
        if(props.token!== '') {
            getPreferences(props.token,props.user).then(
                response=>{
                    setPreferences(response.data)
                }
            )
        }
    },[props.token])
    const changePref =(index:number)=>{
        let p : boolean[] = preferences;
        p[index]= !preferences[index];
        setPreferences(p);
    }
    const save = ()=>{
        setActive(true);
        setTimeout(()=>setActive(false),3000)
        setPrefs(props.token,props.user,preferences).then(
            response=>{

            }
        )
    }
    return (
        <>
            <h2 className='pref-title-wrapper'>{props.idiom.preferences.title}</h2>
            <div className='pref-intro-wrapper'>{props.idiom.preferences.intro}</div>
            <div className='my-profile-preferences-wrapper'>
                <p className='explanaition-wrapper'>{props.idiom.preferences.followTrail}</p>
                <Switch className='switch-wrapper' checked={preferences[0]} onChange={()=>changePref(0)}/>
                <p className='explanaition-wrapper' >{props.idiom.header.quizCompleted}</p>
                <Switch className='switch-wrapper'checked={preferences[1]} onChange={()=>changePref(1)}/>
                <p className='explanaition-wrapper'>{props.idiom.header.trailCommented}</p>
                <Switch className='switch-wrapper'checked={preferences[2]} onChange={()=>changePref(2)}/>
                <p className='explanaition-wrapper'>{props.idiom.header.reportSubmitted}</p>
                <Switch className='switch-wrapper' checked={preferences[3]} onChange={()=>changePref(3)}/>
                <p className='explanaition-wrapper'>{props.idiom.header.newGroupTitle}</p>
                <Switch className='switch-wrapper' checked={preferences[4]} onChange={()=>changePref(4)}/>
                <p className='explanaition-wrapper'>{props.idiom.header.newGroupTrail}</p>
                <Switch className='switch-wrapper'checked={preferences[5]} onChange={()=>changePref(5)}/>
                <p className='explanaition-wrapper'>{props.idiom.header.newGroupQuiz}</p>
                <Switch className='switch-wrapper'checked={preferences[6]} onChange={()=>changePref(6)}/>

            </div>
            <div className='pref-buttons-wrapper'>
                <Button className='button-wrapper' disabled ={active} onClick={save}>{props.idiom.preferences.save}</Button>
                <Button className='button-wrapper' onClick={()=>props.history.push(GeneralServices.paths.home)}>{props.idiom.preferences.cancel}</Button>
            </div>
        </>
    );
}

export default connect(stateToProps, dispatchToProps)(withRouter(Preferences))
