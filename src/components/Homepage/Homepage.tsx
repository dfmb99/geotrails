import React, {ComponentClass, FC} from 'react';
import {dispatchToProps, stateToProps, StoreProps} from "../../store/appStore";
import {RouteComponentProps, withRouter} from "react-router";
import {connect} from "react-redux";
import {Button} from "@material-ui/core";
import './Homepage.css'
import MapOutlinedIcon from '@material-ui/icons/MapOutlined';
import { withScriptjs, withGoogleMap, GoogleMap, Marker } from "react-google-maps"
import GeneralServices from './../../services/GeneralServices.json'
import {WithGoogleMapProps} from "react-google-maps/lib/withGoogleMap";
import {WithScriptjsProps} from "react-google-maps/lib/withScriptjs";

interface IProps extends RouteComponentProps<any>, StoreProps {
}

const MyMapComponent = withScriptjs(withGoogleMap((props: WithGoogleMapProps & WithScriptjsProps) =>
    <GoogleMap
        defaultZoom={8}
        defaultCenter={{ lat: -34.397, lng: 150.644 }}
    >
        <Marker position={{ lat: -34.397, lng: 150.644 }} />
    </GoogleMap>
))

const Homepage : FC<IProps> = (props) => {
  return (
        <div className='map-wrapper'>
        <MyMapComponent
            googleMapURL={GeneralServices.apiKeys.mapsJs}
            loadingElement={<div style={{ height: `100%` }} />}
            containerElement={<div style={{ height: `60vh`, width: '80%', margin: '0 auto' }} />}
            mapElement={<div style={{ height: `100%` }} />}
        />
        </div>
  );
}

export default connect(stateToProps, dispatchToProps)(withRouter(Homepage))
