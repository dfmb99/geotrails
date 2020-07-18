import React, {FC, useEffect, useState} from 'react';
import Map from "../../../utils/Map/Map";
import GeneralServices from "../../../services/GeneralServices.json";
import {RouteComponentProps} from "react-router";
import {dispatchToProps, feedbackToProps, StateProps, stateToProps, StoreProps} from "../../../store/appStore";
import {connect} from "react-redux";
import './ClosebyGeoPoints.css'

interface IProps extends StateProps, RouteComponentProps<any>{

}


export interface ICoords {
    lat: number
    lng: number
}

const ClosebyGeoPoints: FC<IProps> = (props) => {

    const [location, setLocation] = useState<ICoords| undefined>(undefined)


    useEffect(()=>{
        if(props.token !== '')
            getLocation()
    },[props.token])

    const getLocation = () => {
        if (!!navigator.geolocation) {
            navigator.geolocation.getCurrentPosition((position) => {
                    setLocation({lat: position.coords.latitude, lng: position.coords.longitude});
                },
                (err) => {
                    props.setFeedback({type: "error", isOpen: true, message: props.idiom.paths.errorGeolocalization})
                    setLocation(undefined);
                }
            );
        } else {
            props.setFeedback({type: "error", isOpen: true, message: props.idiom.paths.noGeolocalization})
        }
    }


  return (
    <div className='closeby-geopoints-wrapper'>
        <h4 className='closeby-geopoints-title'>{props.idiom.geopoints.closeby}</h4>

        <Map geopoint={undefined} markers={[]}
             dangerMarkers={[]} dangerMarkerHandler={undefined}
             googleMapURL={GeneralServices.apiKeys.mapsJs} onClick={undefined}
             containerElement={
                 <div style={{height: `80vh`, width: '100%', margin: '0 auto', border: '1.5vh solid #3e8e41'}}/>}
             markerHandler={undefined}
             mapElement={<div style={{height: `100%`}}/>} loadingElement={<div style={{height: `100%`}}/>}
             callback={undefined} dangerCallback={undefined} pointCallback={undefined}
             editPath={false} center={ location !== undefined ? new google.maps.LatLng(location) : undefined }
             currentLoc={location !== undefined ? new google.maps.LatLng(location) : undefined } {...props}/>

    </div>
  );
}

export default connect(stateToProps, feedbackToProps)(ClosebyGeoPoints)
