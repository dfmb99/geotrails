import React, {FC, useEffect, useState} from 'react';

import GoogleMapReact from 'google-map-react';
import {IdiomProps, idiomToProps} from "../../../src/store/appStore";
import {connect} from "react-redux";
import GeneralServices from "../../../src/services/GeneralServices.json";
import Marker from "../Marker/Marker";

interface IProps extends IdiomProps {

}


const MapPage : FC<IProps> = (props)=> {
    const [selectedPark, setSelectedPark] = useState(null);



   /* useEffect(() => {
        setSelectedPark(props.parked);
    }, [props.parked])*/


  return (

        <div style={{ height: '100vh', width: '100%' }}>
            <GoogleMapReact
                bootstrapURLKeys={{ key: GeneralServices.apiKeys.mapsJs}}
                defaultCenter={{lat:38.767130, lng:-9.101929}}
                defaultZoom={5}
            >
                <Marker lat = {38.767130} lng={-9.101929}></Marker>
            </GoogleMapReact>

        </div>
    );
}

export default connect(idiomToProps)(MapPage);

  