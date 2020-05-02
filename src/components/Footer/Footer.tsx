import React, {FC} from 'react';
import './Footer.css'
import {IdiomProps, idiomToProps} from "../../store/appStore";
import {connect} from "react-redux";

interface IProps extends IdiomProps {

}

const Footer: FC<IProps> = (props) => {

    return (
        <div className='wrapper-footer'>
            <div className='footer-text'>Powered by Geogrammers.</div>
        </div>
    );
}

export default connect(idiomToProps)(Footer)
