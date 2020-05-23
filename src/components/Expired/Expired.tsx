import React, {FC} from 'react';
import {connect} from "react-redux";
import {IdiomProps, idiomToProps} from "../../store/appStore";
import {RouteComponentProps} from "react-router";
import Logotipo from "../../assets/Logotipo.svg";
import './Expired.css'
import {Button} from "@material-ui/core";
import {resetEmail} from "../../http/http";

interface IProps extends RouteComponentProps<any>, IdiomProps {
}

const Expired: FC<IProps> = (props) => {

    const name: string = props.match.params.id
    const type: number = props.match.params.type

    const click = () => {
        resetEmail(name).then(null)
    }

    return (
        <div className="wrapper-expired">
            <p className='warning-wrapper'>{props.idiom.expired.expire + name + '!' + type}</p>
            <img className='err-logo' src={Logotipo}/>
            <p className='warning-wrapper' style={{marginTop: '10vh'}}
               onClick={() => props.history.push('/')}>{props.idiom.expired.text}</p>
            {type === 0 ? <Button onClick={click} className='request-button'>{props.idiom.expired.send}</Button> : null}
        </div>
    );
}

export default connect(idiomToProps)(Expired);
  