import React, {FC, useEffect, useState} from 'react';
import {GoogleMap} from "react-google-maps";
import {IdiomProps, idiomToProps} from "../../../src/store/appStore";
import {connect} from "react-redux";

interface IProps extends IdiomProps {
    parked: any
}

const MapPage : FC<IProps> = (props)=> {
    const [selectedPark, setSelectedPark] = useState(null);
    useEffect(() => {
        setSelectedPark(props.parked);
    }, [props.parked])



  return (
      <GoogleMap
          defaultZoom={5}
          defaultCenter={{lat:38.767819,long:-9.103685}}
      />
  );
}

export default connect(idiomToProps)(MapPage);
  