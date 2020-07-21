import React, {FC} from 'react'
import {RouteComponentProps, withRouter} from "react-router"
import {dispatchToProps, idiomToProps, StoreProps} from "../../store/appStore"
import {connect} from "react-redux"
import './Header.css'
import {changeIdiom} from "../../App"

interface IProps extends RouteComponentProps<any>, StoreProps {
}

const Header : FC<IProps> = (props) => {

    return (
        <React.Fragment>
            <div className='header-wrapper'>
                <div className='flags-wrapper'>
                    <span onClick={() => props.setIdiom(changeIdiom('pt'))}>Português</span>
                    <span onClick={() => props.setIdiom(changeIdiom('en'))}>English</span>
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
  