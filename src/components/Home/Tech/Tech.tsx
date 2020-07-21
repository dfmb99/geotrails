import React, {FC} from 'react';
import {IdiomProps, idiomToProps} from "../../../store/appStore";
import './Tech.css'
import {connect} from "react-redux";
import {Avatar} from "@material-ui/core";

interface IProps extends IdiomProps {
}

const Tech: FC<IProps> = (props) => {

    const ANDROID : string = 'https://www.android.com/intl/pt_pt/'
    const JAVA : string = 'https://www.java.com/en/'
    const REACT : string = 'https://reactjs.org/'
    const TYPESCRIPT : string = 'https://www.typescriptlang.org/'
    const SPRING : string = 'https://spring.io/'

    const open = (arg: string) => {
        window.open(arg, '_blank')
    }

    return (
        <div className='tech-wrapper'>
            <div className='tech-div-wrapper' onClick={() => open(ANDROID)}>
                <Avatar className='tech-avatar-wrapper' src={require('./../../../assets/android.png')}/>
            </div>
            <div className='tech-div-wrapper' onClick={() => open(JAVA)}>
                <Avatar className='tech-avatar-wrapper' src={require('./../../../assets/java.png')}/>
            </div>
            <div className='tech-div-wrapper' onClick={() => open(REACT)}>
                <Avatar className='tech-avatar-wrapper' src={require('./../../../assets/react.png')}/>
            </div>
            <div className='tech-div-wrapper' onClick={() => open(TYPESCRIPT)}>
                <Avatar className='tech-avatar-wrapper' src={require('./../../../assets/typescript.png')}/>
            </div>
            <div className='tech-div-wrapper' onClick={() => open(SPRING)}>
                <Avatar className='tech-avatar-wrapper' src={require('./../../../assets/spring.png')}/>
            </div>
        </div>
    )
}

export default connect(idiomToProps)(Tech)
  