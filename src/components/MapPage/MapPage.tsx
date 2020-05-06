import React, {FC, useEffect, useState} from 'react';
import {GoogleMap, withGoogleMap, withScriptjs} from "react-google-maps";
import {IdiomProps, idiomToProps} from "../../../src/store/appStore";
import {connect} from "react-redux";

interface IProps extends IdiomProps {

}

function Map(){
    return (
        <GoogleMap
            defaultZoom={5}
            defaultCenter={{lat:38.767819,long:-9.103685}}
        />
    );

}
const MapPage : FC<IProps> = (props)=> {
    const [selectedPark, setSelectedPark] = useState(null);

    const WrappedMap = withScriptjs(withGoogleMap(Map));

   /* useEffect(() => {
        setSelectedPark(props.parked);
    }, [props.parked])*/


  return (
     <div></div>
  );
}

export default connect(idiomToProps)(MapPage);
  