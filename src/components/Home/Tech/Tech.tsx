import React, {FC} from 'react';
import {IdiomProps, idiomToProps} from "../../../store/appStore";
import './Tech.css'
import {connect} from "react-redux";
import {Avatar} from "@material-ui/core";

interface IProps extends IdiomProps {
}

const Tech: FC<IProps> = (props) => {
    return (
        <div className='tech-wrapper'>
            <h4 className='h4-style'>{props.idiom.home.mobile}</h4>
            <div className='tech-flex-wrapper'>
                <div className='button-wrapper' onClick={() => window.open('https://www.android.com/intl/pt_pt/', '_blank')}>
                    <Avatar src={require('./../../../assets/android.png')}/>
                </div>
                <div className='button-wrapper' onClick={() => window.open('https://www.java.com/en/', '_blank')}>
                    <Avatar src={require('./../../../assets/java.png')}/>
                </div>
            </div>
            <p className='description-style'>{props.idiom.home.android}</p>
            <h4 className='h4-style'>{props.idiom.home.web}</h4>
            <div className='tech-flex-wrapper'>
                <div className='button-wrapper' onClick={() => window.open('https://reactjs.org/', '_blank')}>
                    <Avatar src={require('./../../../assets/react.png')}/>
                </div>
                <div className='button-wrapper' onClick={() => window.open('https://www.typescriptlang.org/', '_blank')}>
                    <Avatar src={require('./../../../assets/typescript.png')}/>
                </div>
            </div>
            <p className='description-style'>{props.idiom.home.react}</p>
            <h4 className='h4-style'>{props.idiom.home.server}</h4>
            <div className='tech-flex-wrapper'>
                <div className='button-wrapper' onClick={() => window.open('https://spring.io/', '_blank')}>
                    <Avatar src={require('./../../../assets/spring.png')}/>
                </div>
                <div className='button-wrapper' onClick={() => window.open('https://www.java.com/en/', '_blank')}>
                    <Avatar src={require('./../../../assets/java.png')}/>
                </div>
            </div>
            <p className='description-style'>{props.idiom.home.spring}</p>
        </div>
    )
}

export default connect(idiomToProps)(Tech)
  