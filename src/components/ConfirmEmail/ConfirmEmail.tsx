import React, {FC, useEffect, useState} from 'react';
import {RouteComponentProps} from "react-router";
import {IdiomProps, idiomToProps} from "../../store/appStore";
import {connect} from "react-redux";
import './ConfirmEmail.css'
import {doConfirm} from "../../http/http";
import base64url from "base64url";


interface IProps extends RouteComponentProps<any>, IdiomProps {

}

const ConfirmEmail: FC<IProps> = (props) => {

    const name: string = props.match.params.id

    const [timeLeft, setTimeLeft] = useState(5)

    useEffect(() => {
        if (timeLeft === 0)
            props.history.push('/')
        else
            setTimeout(() => {
                setTimeLeft(timeLeft - 1);
            }, 1000)
    })

    useEffect(() => {
        doConfirm(name).then(response => {})
    }, [])

    return (
        <div className='confirm-wrapper'>
            <img className='confirm-pic' src='https://storage.googleapis.com/geotrails.appspot.com/system/logo.svg'/>
            <br/>
            <p className="log-in-now">{props.idiom.confirm + base64url.decode(name) + '.'}</p>
            <p className="log-in-now">{props.idiom.redirect + timeLeft + '.'}</p>
        </div>
    );
}

export default connect(idiomToProps)(ConfirmEmail);
  