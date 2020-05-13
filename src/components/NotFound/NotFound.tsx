import React, {FC} from 'react';
import './NotFound.css'
import Logotipo from "../../assets/Logotipo.svg"
import {IdiomProps, idiomToProps} from "../../store/appStore";
import {connect} from "react-redux";
import {RouteComponentProps} from "react-router";

interface IProps extends RouteComponentProps<any>, IdiomProps {
}

const NotFound: FC<IProps> = (props) => {
    return (
        <div className="wrapper-nomatch">
            <p className='warning-wrapper'>404 Not Found</p>
            <img className='err-logo' src={Logotipo}/>
            <p className='warning-wrapper' style={{marginTop: '10vh'}} onClick={() => props.history.push('/')}>{props.idiom.notFound}</p>
        </div>
    );
}

export default connect(idiomToProps)(NotFound);
  