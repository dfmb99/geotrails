import React, {FC, useEffect} from 'react';
import {RouteComponentProps} from "react-router";
import {feedbackToProps, IdiomProps, idiomToProps} from "../../store/appStore";
import {connect} from "react-redux";
import './ConfirmEmail.css'
import {doConfirm} from "../../http/http";
import base64url from "base64url";


interface IProps extends RouteComponentProps<any>, IdiomProps {

}

const ConfirmEmail: FC<IProps> = (props) => {

    const name: string = props.match.params.id

    useEffect(() => {
        doConfirm(name).then(response => {})
    })

    return (
        <div className='confirm-wrapper'>
            <img className='confirm-pic' src={require('./../../assets/geotrails.svg')}/>
            <br/>
            {props.idiom.confirm + base64url.decode(name) + '.'}
        </div>
    );
}

export default connect(idiomToProps)(ConfirmEmail);
  