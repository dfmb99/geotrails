import React, {FC} from 'react';
import {RouteComponentProps, withRouter} from "react-router";
import {dispatchToProps, idiomToProps, StoreProps} from "../../store/appStore";
import {connect} from "react-redux"
import './Header.css'
import {Avatar} from "@material-ui/core";
import {changeIdiom} from "../../App";

interface IProps extends RouteComponentProps<any>, StoreProps {
}

const Header : FC<IProps> = (props) => {

    return (
        <React.Fragment>
            <div className='header-wrapper'>
                <div className='flags-wrapper'>
                    <Avatar src={require('./../../assets/pt.jpg')} onClick={() => props.setIdiom(changeIdiom('pt'))}/>
                    <Avatar src={require('./../../assets/en.png')} onClick={() => props.setIdiom(changeIdiom('en'))}/>
                </div>
                <p className='center-wrapper'>
                    <span className='geotrails-wrapper'>GeoTrails </span>
                    <span className='by-geogrammers-wrapper'>by Geogrammers</span>
                </p>
            </div>
        </React.Fragment>
    )
}

export default connect(idiomToProps, dispatchToProps)(withRouter(Header))
  