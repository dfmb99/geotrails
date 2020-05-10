import React, {FC} from 'react';
import {GoLocation} from 'react-icons/go';
import {MdMyLocation} from 'react-icons/md';

import './Marker.css';

interface IProps{
    lat : number
    lng: number
    onClick: any
}

const Marker: FC<IProps> = (props)=>{
  return (

        <MdMyLocation onClick = {props.onClick} className = "marker" style = {{marginLeft : "-0.7vh", marginTop:"-2vh"}}/>



  );
}

export default Marker;
  